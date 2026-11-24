package com.codewithdondamzy.librarymanagementsystem.service;

//import com.codewithdondamzy.librarymanagementsystem.Utils.EmailValidator;
import com.codewithdondamzy.librarymanagementsystem.Config.JwtService;
import com.codewithdondamzy.librarymanagementsystem.Config.UserPrincipal;
import com.codewithdondamzy.librarymanagementsystem.Utils.AppConfig;
import com.codewithdondamzy.librarymanagementsystem.dtos.Request.*;
import com.codewithdondamzy.librarymanagementsystem.dtos.Response.*;
import com.codewithdondamzy.librarymanagementsystem.models.*;
import com.codewithdondamzy.librarymanagementsystem.repository.*;
//import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import jakarta.mail.MessagingException;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.*;
import java.util.stream.Collectors;

import static java.time.temporal.ChronoUnit.DAYS;

@Slf4j
@Service
public class UserServiceImpl implements UserService {
    private final UserRepository userRepository;
    private final BookRepository bookRepository;
    private final LoanRepository loanRepository;
    private final LibraryRepository libraryRepository;
    private final AppConfig appConfig;
    private final EmailService emailService;
    private final JwtService jwtService;
    private final AuthenticationManager authenticationManager;
    private final UserDetailsService userDetailsService;
    private final LibraryCategoryRepository libraryCategoryRepository;
    private final FineRepository fineRepository;
    private final PasswordEncoder passwordEncoder;
//    private final EmailValidator emailValidator;

    public UserServiceImpl(UserRepository userRepository, BookRepository bookRepository, LoanRepository loanRepository, AppConfig appConfig, EmailService emailService, LibraryRepository libraryRepository, LibraryRepository libraryRepository1, JwtService jwtService, AuthenticationManager authenticationManager, UserDetailsService userDetailsService, LibraryCategoryRepository libraryCategoryRepository, FineRepository fineRepository, PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.bookRepository = bookRepository;
        this.loanRepository = loanRepository;
//        this.emailValidator = emailValidator;
        this.appConfig = appConfig;
//        this.emailService = emailService;
        this.emailService = emailService;
        this.libraryRepository = libraryRepository1;
        this.jwtService = jwtService;
        this.authenticationManager = authenticationManager;
        this.userDetailsService = userDetailsService;
        this.libraryCategoryRepository = libraryCategoryRepository;
        this.fineRepository = fineRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    public CreateUserResponse createUser(CreateUserRequest createUserRequest) {
        CreateUserResponse createUserResponse = new CreateUserResponse();
        Optional<User> userToCreate =
                userRepository.findUserByEmailAddress(createUserRequest.getEmailAddress());

        if (userToCreate.isPresent()) {
            createUserResponse.setStatusCode(400);
            createUserResponse.setMessage("User with this email address already exists");
            return createUserResponse;
        }
        Optional<Library> library = libraryRepository.findLibrariesByLibraryName(createUserRequest.getLibraryName());
        if (library.isEmpty()) {
            createUserResponse.setStatusCode(404);
            createUserResponse.setMessage("Library not found");
            return createUserResponse;
        }
//        String encryptPassword = appConfig.passwordEncoder().encode(createUserRequest.getPassword());
        User user = User.builder()
                .emailAddress(createUserRequest.getEmailAddress())
                .userUUID(UUID.randomUUID().toString())
                .firstName(createUserRequest.getFirstName())
                .LastName(createUserRequest.getLastName())
                .lastFineAmount(createUserRequest.getLastFineAmount())
                .phoneNumber(createUserRequest.getPhoneNumber())
                .userName(createUserRequest.getUsername())
                .password(passwordEncoder.encode(createUserRequest.getPassword()))
                .userMembershipType(createUserRequest.getUserMembershipType() != null ?
                        createUserRequest.getUserMembershipType() : UserMembershipType.STAFF)
                .isPaidFine(false)
                .lastFinePaidDate(createUserRequest.getLastFinePaidDate())
                .library(library.get())
                .build();
        userRepository.save(user);
//        emailService.sendEmail(user.getEmailAddress(), user.getFirstName(), "879014");
        try {
            emailService.emailForAssignRole(user.getEmailAddress(), user.getFirstName());
        } catch (MessagingException e) {
            createUserResponse.setStatusCode(404);
            createUserResponse.setMessage("Cannot assign role to user, please try again later");
            return createUserResponse;
        }
        createUserResponse.setStatusCode(200);
        createUserResponse.setMessage("User added successfully");
        createUserResponse.setData(user);
//        createUserResponse.setUser(user);
//        createUserResponse.setUserMembershipType(UserMembershipType.STAFF);
//        createUserResponse.setLibrary(createUserRequest.getLibrary());
        return createUserResponse;
    }

    @Override
    public CreateUserResponse userLogin(CreateUserLoginRequest createUserLoginRequest) {
        CreateUserResponse createUserResponse = new CreateUserResponse();
        try {
            // 🔐 Authenticate credentials using Spring Security
            authenticationManager.authenticate(
                    new UsernamePasswordAuthenticationToken(
                            createUserLoginRequest.getUsername(),
                            createUserLoginRequest.getPassword()
                    )
            );

            // ✅ Find a user after successful authentication
            Optional<User> user = userRepository.findUserByUserName(createUserLoginRequest.getUsername());
            if (user.isEmpty()) {
                createUserResponse.setStatusCode(404);
                createUserResponse.setMessage("User not found!");
                return createUserResponse;
            }
            User loggedInUser = user.get();
            String otp = jwtService.generateOtp();
            // 🎟️ Generate JWT token
            System.out.println("User Membership Type: " + loggedInUser.getUserMembershipType());
            System.out.println("Raw password: " + createUserLoginRequest.getPassword());
            String token = jwtService.generateToken(new UserPrincipal(loggedInUser));
            createUserResponse.setStatusCode(200);
            createUserResponse.setMessage("Login successful!");
            createUserResponse.setToken(token);
            createUserResponse.setData(loggedInUser);
            return createUserResponse;

        } catch (Exception e) {
            e.printStackTrace();
            createUserResponse.setStatusCode(401);
            createUserResponse.setMessage("Invalid credentials, please check your email or password.");
            return createUserResponse;
        }
    }


    @Override
    public CreateUserResponse verifyUser(CreateUserLoginRequest createUserLoginRequest, Authentication authentication) {
        CreateUserResponse createUserResponse = new CreateUserResponse();
        authentication = authenticationManager.authenticate(new
                UsernamePasswordAuthenticationToken(
                createUserLoginRequest.getUsername(),
                createUserLoginRequest.getPassword()));
        if (!authentication.isAuthenticated()) {
            createUserResponse.setStatusCode(401);
            createUserResponse.setMessage("Invalid Credentials, email or password incorrect!!");
            return createUserResponse;
        }

        createUserResponse.setStatusCode(200);
        createUserResponse.setMessage("Verification successful!");
        createUserResponse.setData(authentication);
        return createUserResponse;
    }

    @Override
    public GetUserResponse getUserById(Long id) {
        GetUserResponse getUserResponse = new GetUserResponse();
        Optional<User> user = userRepository.findUserById(id);
        if (user.isEmpty()) {
            getUserResponse.setStatusCode(404);
            getUserResponse.setMessage("User not found");
            return getUserResponse;
        }
        User userToGet = user.get();
        getUserResponse.setStatusCode(200);
        getUserResponse.setMessage("User found successfully");
        getUserResponse.setUser(userToGet);
        return getUserResponse;
    }

    @Override
    public UpdateUserResponse updateUser(CreateUserRequest createUserRequest, Long id) {
        UpdateUserResponse updateUserResponse = new UpdateUserResponse();
        try {
            Optional<User> existingUser = userRepository.findById(id);
            if (existingUser.isEmpty()) {
                updateUserResponse.setStatusCode(404);
                updateUserResponse.setMessage("User not found");
                return updateUserResponse;
            }
            User userToUpdate = getUser(createUserRequest, existingUser);
            userRepository.save(userToUpdate);
            updateUserResponse.setStatusCode(200);
            updateUserResponse.setMessage("User updated successfully");
            updateUserResponse.setData(userToUpdate);
            return updateUserResponse;
        } catch (Exception e) {
            e.printStackTrace();
            updateUserResponse.setStatusCode(500);
            updateUserResponse.setMessage("Error updating user");
            return updateUserResponse;
        }
    }

    private static User getUser(CreateUserRequest createUserRequest, Optional<User> existingUser) {
        Library library = new Library();
        User userToUpdate = existingUser.get();
        userToUpdate.setFirstName(createUserRequest.getFirstName());
        userToUpdate.setLastName(createUserRequest.getLastName());
        userToUpdate.setEmailAddress(createUserRequest.getEmailAddress());
        userToUpdate.setPhoneNumber(createUserRequest.getPhoneNumber());
        userToUpdate.setFineAmount(createUserRequest.getLastFineAmount());
        userToUpdate.setLastFinePaidDate(createUserRequest.getLastFinePaidDate());
        userToUpdate.setLibrary(library);
        return userToUpdate;
    }

    @Override
    public DeleteUserResponse deleteUser(Long id) {
        DeleteUserResponse deleteUserResponse = new DeleteUserResponse();
        try {
            Optional<User> existingUser = userRepository.findById(id);
            if (existingUser.isEmpty()) {
                deleteUserResponse.setStatusCode(404);
                deleteUserResponse.setMessage("User not found");
                return deleteUserResponse;
            }
            User userToDelete = existingUser.get();
            userRepository.delete(userToDelete);
            deleteUserResponse.setStatusCode(200);
            deleteUserResponse.setMessage("User deleted successfully");
            return deleteUserResponse;
        } catch (Exception e) {
            e.printStackTrace();
            deleteUserResponse.setStatusCode(500);
            deleteUserResponse.setMessage("Error deleting user");
            return deleteUserResponse;
        }
    }

    @Override
    public GetUserResponse getAllUsers(Pageable pageable) {
        GetUserResponse getUserResponse = new GetUserResponse();
        try {
            Page<User> userPage = userRepository.findAll(pageable);

            List<User> userPageList = userPage.getContent();
            Map<String, Object> responseData = new HashMap<>();
            responseData.put("users", userPageList);
            responseData.put("currentPage", userPage.getNumber());
            responseData.put("pageSize",userPage.getSize());
            responseData.put("totalElements",userPage.getTotalElements());
            responseData.put("totalPages",userPage.getTotalPages());
            responseData.put("hasNext",userPage.hasNext());
            responseData.put("hasPrevious",userPage.hasPrevious());

            getUserResponse.setStatusCode(200);
            getUserResponse.setMessage("Users found successfully");
            getUserResponse.setData(responseData);
            return getUserResponse;
        } catch (Exception e) {
            getUserResponse.setStatusCode(500);
            getUserResponse.setMessage("Sorry, Library user fetch fail!!");
            return getUserResponse;
        }
    }

    @Override
    public GetUserResponse borrowBookByBookTitle(String title, Authentication authentication) {
        GetUserResponse getUserResponse = new GetUserResponse();
        try {
            String userName = authentication.getName();
            Optional<Book> existingBook = bookRepository.findBookByTitle(title);
            Optional<User> existingUser = userRepository.findUserByUserName(userName);
            if (existingBook.isEmpty()) {
                getUserResponse.setStatusCode(404);
                getUserResponse.setMessage("Book with title " + title + " not found");
                return getUserResponse;
            }
            if (existingUser.isEmpty()) {
                getUserResponse.setStatusCode(404);
                getUserResponse.setMessage("User with username " + userName + " not found");
                return getUserResponse;
            }
            User user = existingUser.get();
            Book bookToBorrow = existingBook.get();
            if (!bookToBorrow.isAvailable()) {
                getUserResponse.setStatusCode(400);
                getUserResponse.setMessage("Book borrowed already");
                return getUserResponse;
            }
            Loan loan = new Loan();
            loan.setUser(user);
            loan.setBook(bookToBorrow);
            loan.setLoanDate(LocalDate.now());
            loan.setReturnDate(LocalDate.now().plusDays(3));
            loan.setLoanUUID(UUID.randomUUID().toString());
            loan.setBookTitle(bookToBorrow.getTitle());
            loan.setFineAmount(user.getFineAmount());
            loan.setLibraryCategory(String.valueOf(bookToBorrow.getCategory()));
            loan.setReturnedBook(false);
            bookToBorrow.setAvailable(false);
            bookToBorrow.setStatus(BookStatus.BORROWED);
            bookRepository.save(bookToBorrow);
            loanRepository.save(loan);
            getUserResponse.setStatusCode(200);
            getUserResponse.setMessage("Book borrowed successfully");
            getUserResponse.setData(bookToBorrow);
            return getUserResponse;
        } catch (Exception e) {
            e.printStackTrace();
            getUserResponse.setStatusCode(500);
            getUserResponse.setMessage("An unexpected error occurred,please try again later");
            return getUserResponse;
        }
    }

    @Override
    public GetUserResponse returnBookById(Long bookId, Authentication authentication) {
        GetUserResponse response = new GetUserResponse();
        try {
            // 1. Get the logged-in user's name
            String userName = authentication.getName();
            // 2. Find user
            User user = userRepository.findUserByUserName(userName)
                    .orElseThrow(() -> new RuntimeException("User not found"));
            // 3. Find the book
            Book book = bookRepository.findById(bookId)
                    .orElseThrow(() -> new RuntimeException("Book not found"));
            // 4. Find the loan belonging to THIS USER for THIS book
            Optional<Loan> loan = loanRepository.findLoanByUser_UserNameAndBook_Id(user.getUserName(), bookId);
            if (loan.isEmpty()) {
                response.setStatusCode(404);
                response.setMessage("Loan for user with username " + userName + "and book with id " + bookId + " not found");
                return response;
            }
//            (() -> new RuntimeException("You did not borrow this book"));
            // 5. Mark the loan as returned
            Loan loanToReturn = loan.get();
            loanToReturn.setReturnedBook(true);
            loanToReturn.setReturnDate(LocalDate.now());
            loanRepository.save(loanToReturn);
            // 6. Update book status
            book.setAvailable(true);
            book.setStatus(BookStatus.AVAILABLE);
            bookRepository.save(book);

            // 7. Check for overdue fine
            if (loanToReturn.getReturnDate().isBefore(LocalDate.now())) {
                long daysLate = DAYS.between(loanToReturn.getReturnDate(), LocalDate.now());
                Fine fine = new Fine();
                fine.setUser(user);
                fine.setLoan(loanToReturn);
                fine.setAmount(daysLate * 50); // example fine calculation
                fine.setFineStatus(FineStatus.UNPAID);
                fineRepository.save(fine);
            }
            // 8. Prepare response
            response.setStatusCode(200);
            response.setMessage("Book returned successfully");
            response.setData(book);
            return response;

        } catch (Exception e) {
            response.setStatusCode(500);
            response.setMessage("An unexpected error occurred");
            return response;
        }
    }


    @Override
    public GetUserResponse viewAvailableBooks() {
        GetUserResponse getUserResponse = new GetUserResponse();
        List<Book> availableBooks = bookRepository.findByAvailableTrue();
        if (availableBooks.isEmpty()) {
            getUserResponse.setStatusCode(404);
            getUserResponse.setMessage("Book not found");
            return getUserResponse;
        } else {
            getUserResponse.setStatusCode(200);
            getUserResponse.setMessage("Available books found successfully");
            getUserResponse.setData(availableBooks);
            return getUserResponse;
        }
    }

    @Override
    public GetUserResponse searchBooks(String title) {
        GetUserResponse getUserResponse = new GetUserResponse();
        try {
            List<Book> book = bookRepository.searchBookByTitle(title);
            if (book.isEmpty()) {
                getUserResponse.setStatusCode(404);
                getUserResponse.setMessage("Books not found");
                return getUserResponse;
            }
            bookRepository.saveAll(book);
            getUserResponse.setStatusCode(200);
            getUserResponse.setMessage("Book found successfully");
            getUserResponse.setData(book);
            return getUserResponse;
        } catch (Exception e) {
            getUserResponse.setStatusCode(400);
            getUserResponse.setMessage("Invalid title");
            return getUserResponse;
        }
    }

    @Override
    public GetUserResponse viewBurrowingHistory(Long id) {
        GetUserResponse getUserResponse = new GetUserResponse();
        try {
            Optional<Loan> loans = loanRepository.findById(id);
            if (loans.isEmpty()) {
                getUserResponse.setStatusCode(404);
                getUserResponse.setMessage("Loans not found");
                return getUserResponse;
            }
            Loan loan = loans.get();
            getUserResponse.setStatusCode(200);
            getUserResponse.setMessage("Loans found successfully");
            getUserResponse.setData(loan);
            return getUserResponse;
        } catch (Exception e) {
            getUserResponse.setStatusCode(400);
            getUserResponse.setMessage("Invalid loan");
            return getUserResponse;
        }
    }

    @Override
    public CreateUserResponse findUserByEmail(String emailAddress) {
        CreateUserResponse createUserResponse = new CreateUserResponse();
        try {
            Optional<User> existingUser = userRepository.findUserByEmailAddress(emailAddress);
            if (existingUser.isEmpty()) {
                createUserResponse.setStatusCode(404);
                createUserResponse.setMessage("User not found");
                return createUserResponse;
            }
            User userToGet = existingUser.get();
            createUserResponse.setStatusCode(200);
            createUserResponse.setMessage("User found successfully");
            createUserResponse.setData(userToGet);
//            createUserResponse.setUser(userToGet);
            return createUserResponse;
        } catch (Exception e) {
            createUserResponse.setStatusCode(400);
            createUserResponse.setMessage("Invalid email address");
            return createUserResponse;
        }
    }

    @Override
    public GetUserResponse viewBorrowingHistory(Long userId, Authentication authentication) {
        GetUserResponse getUserResponse = new GetUserResponse();
        Optional<User> user = userRepository.findUserById(userId);
        String emailAddress = authentication.getName();

        if (user.isEmpty()) {
            getUserResponse.setStatusCode(404);
            getUserResponse.setMessage("User with id " + userId + " borrow history not found");
            return getUserResponse;
        }
        if (!user.get().getEmailAddress().equals(emailAddress)) {
            getUserResponse.setStatusCode(400);
            getUserResponse.setMessage("Sorry,you are not allowed to view another user's borrow history");
            return getUserResponse;
        }
        List<Book> history = user.get().getBrowsingHistory();
        if (history.isEmpty()) {
            getUserResponse.setStatusCode(403);
            getUserResponse.setMessage("User borrow history is empty!");
            getUserResponse.setData(Collections.EMPTY_LIST);
            return getUserResponse;
        }
        List<String> userHistory = new ArrayList<>();
        for (Book book : history) {
            userHistory.add(book.getTitle());
            getUserResponse.setData(userHistory);// pick only the title of the book
        }
        getUserResponse.setStatusCode(200);
        getUserResponse.setMessage("User borrowing history viewed successfully");
        getUserResponse.setData(history);
        return getUserResponse;
    }

//    @Override
//    public GetUserResponse checkSearchHistory() {
//        GetUserResponse getUserResponse = new GetUserResponse();
//        User searchHistory = userRepository.viewBrowsingHistory();
//        if(searchHistory == null) {
//            getUserResponse.setStatusCode(404);
//            getUserResponse.setMessage("search history is empty!");
//            return getUserResponse;
//        } else {
//            getUserResponse.setStatusCode(200);
//            getUserResponse.setMessage("search history found successfully");
//            return getUserResponse;
//        }
//    }

    @Override
    public GetUserResponse payFine(Authentication authentication, Long fineId, Long loanId) {
        GetUserResponse getUserResponse = new GetUserResponse();
        try {
            String userName = authentication.getName();
            User user = userRepository.findUserByUserName(userName).orElseThrow(()
                    -> new RuntimeException("User not found"));
            Fine fine = fineRepository.findById(fineId).orElseThrow(()
                    -> new RuntimeException("Fine not found"));
            Loan loan = loanRepository.findById(loanId).orElseThrow(()
                    -> new RuntimeException("Loan not found"));
            if (!fine.getUser().getUserName().equals(userName)) {
                getUserResponse.setStatusCode(400);
                getUserResponse.setMessage("Fine does not belong to the user!");
                return getUserResponse;
            }
            if (!fine.getLoan().getId().equals(loanId) || !fine.getLoan().getUser().getUserName().equals(userName)) {
                getUserResponse.setStatusCode(400);
                getUserResponse.setMessage("Fine does not belong to the loan and user!");
                return getUserResponse;
            }

            if (!fine.getUser().isPaidFine()) {
                getUserResponse.setStatusCode(403);
                getUserResponse.setMessage("User has not paid fine!");
                return getUserResponse;
            }
            fine.getUser().setPaidFine(true);
            fineRepository.save(fine);
            getUserResponse.setStatusCode(200);
            getUserResponse.setMessage("Fine paid successfully");
            getUserResponse.setUser(user);
            return getUserResponse;
        } catch (RuntimeException e) {
            getUserResponse.setStatusCode(500);
            getUserResponse.setMessage("Error paying fine,no fine found");
            return getUserResponse;
        }
    }

    @Override
    public DeleteUserResponse deleteLibrarianById(Long id, UserMembershipType userMembershipType) {
        DeleteUserResponse deleteUserResponse = new DeleteUserResponse();
        try {
            Optional<User> librarianToDelete = userRepository.findUserById(id);
            if (librarianToDelete.isEmpty()) {
                deleteUserResponse.setStatusCode(404);
                deleteUserResponse.setMessage("Librarian not found");
                return deleteUserResponse;
            }
            User userToDelete = librarianToDelete.get();
            if (!userToDelete.getUserMembershipType().equals(UserMembershipType.LIBRARIAN)) {
                deleteUserResponse.setStatusCode(400);
                deleteUserResponse.setMessage("User is not a librarian, cannot be deleted!!");
                return deleteUserResponse;
            }
            userRepository.delete(userToDelete);
            deleteUserResponse.setStatusCode(200);
            deleteUserResponse.setMessage("Librarian deleted successfully");
            return deleteUserResponse;
        } catch (Exception e) {
            deleteUserResponse.setStatusCode(500);
            deleteUserResponse.setMessage("Error deleting librarian");
            return deleteUserResponse;
        }
    }

    @Override
    public CreateUserResponse addBook(CreateBookRequest createBookRequest, CreateLibraryRequest createLibraryRequest,
                                      CreateLibraryCategoryRequest createLibraryCategoryRequest) {
        CreateUserResponse createUserResponse = new CreateUserResponse();
        try {
            Optional<Book> bookToAdd = bookRepository.findBookByTitle(createBookRequest.getTitle());
            Optional<Library> library = libraryRepository.findLibrariesByLibraryName(createLibraryRequest
                    .getLibraryName());
            Optional<LibraryCategory> libraryCategory = libraryCategoryRepository.
                    findLibraryCategoriesByCategoryName(createLibraryCategoryRequest.getCategoryName());
            if (bookToAdd.isPresent() && library.isPresent() && libraryCategory.isPresent()) {
                createUserResponse.setStatusCode(400);
                createUserResponse.setMessage("Book already exists in " + createLibraryRequest.getLibraryName()
                        + "and found in " + createLibraryCategoryRequest.getCategoryName() + " cannot be added again");
                return createUserResponse;
            }
            Library libraryToAdd = library.get();
            LibraryCategory category = libraryCategory.get();
            Book newBook = Book.builder()
                    .title(createBookRequest.getTitle())
                    .author(createBookRequest.getAuthor())
                    .edition(createBookRequest.getEdition())
                    .bookUUID(UUID.randomUUID().toString())
                    .isbn(createBookRequest.getIsbn())
                    .available(true)
                    .status(BookStatus.AVAILABLE)
                    .publisher(createBookRequest.getPublisher())
                    .library(libraryToAdd)
                    .category(category)
                    .build();
            bookRepository.save(newBook);
            createUserResponse.setStatusCode(200);
            createUserResponse.setMessage("Book added successfully");
            createUserResponse.setData(newBook);
            return createUserResponse;
        } catch (Exception e) {
            createUserResponse.setStatusCode(500);
            createUserResponse.setMessage("Error adding book");
            return createUserResponse;
        }
    }

    @Override
    public DeleteUserResponse deleteBookById(Long id) {
        DeleteUserResponse deleteUserResponse = new DeleteUserResponse();
        try {
            Optional<Book> bookToDelete = bookRepository.findBookById(id);
            if (bookToDelete.isEmpty()) {
                deleteUserResponse.setStatusCode(404);
                deleteUserResponse.setMessage("Book with id " + id + " not found");
                return deleteUserResponse;
            }
            bookRepository.delete(bookToDelete.get());
            deleteUserResponse.setStatusCode(200);
            deleteUserResponse.setMessage("Book deleted successfully");
            return deleteUserResponse;
        } catch (Exception e) {
            deleteUserResponse.setStatusCode(500);
            deleteUserResponse.setMessage("Error deleting book");
            return deleteUserResponse;
        }
    }

    @Override
    public GetUserResponse receiveBook(Long userId, Long id) {
        GetUserResponse getUserResponse = new GetUserResponse();
        try {
            User userToReturnBook = userRepository.findById(userId).orElseThrow(()
                    -> new RuntimeException("User not found"));
            Book bookToReceive = bookRepository.findById(id).orElseThrow(()
                    -> new RuntimeException("Book not found"));

            if (!bookToReceive.getStatus().equals(BookStatus.AVAILABLE)) {
                getUserResponse.setStatusCode(404);
                getUserResponse.setMessage("Book with id " + id + " not available");
                return getUserResponse;
            }
//        update book status
            bookToReceive.setStatus(BookStatus.AVAILABLE);
            bookRepository.save(bookToReceive);
//        update user status
            userToReturnBook.getUserMembershipType();
            getUserResponse.setStatusCode(200);
            getUserResponse.setMessage("Book received successfully!!");
            getUserResponse.setData(bookToReceive);
            return getUserResponse;
        } catch (RuntimeException e) {
            getUserResponse.setStatusCode(500);
            getUserResponse.setMessage("Error receiving book");
            return getUserResponse;
        }
    }

    @Override
    public GetUserResponse manageUser(String emailAddress, Authentication authentication) {
        GetUserResponse getUserResponse = new GetUserResponse();
        try {
            String username = authentication.getName();
            Optional<User> user = userRepository.findUserByEmailAddress(emailAddress);
            if (user.isEmpty()) {
                getUserResponse.setStatusCode(400);
                getUserResponse.setMessage("User with emailAddress " + emailAddress + " not found");
                return getUserResponse;
            }
            if (user.get().getUserName().equals(username)) {
                getUserResponse.setStatusCode(401);
                getUserResponse.setMessage("You cannot manage yourself!!");
                return getUserResponse;
            }
            User userToManage = user.get();
            if (!userToManage.getUserMembershipType().equals(UserMembershipType.LIBRARIAN) &&
                    !userToManage.getUserMembershipType().equals(UserMembershipType.STAFF)
                    && !userToManage.getUserMembershipType().equals(UserMembershipType.STUDENT)
                    && !userToManage.getUserMembershipType().equals(UserMembershipType.ADMIN)) {
                getUserResponse.setStatusCode(402);
                getUserResponse.setMessage("User is not a member yet!!");

                return getUserResponse;
            }
            userToManage.setUserMembershipType(UserMembershipType.GUEST);
            getUserResponse.setStatusCode(200);
            getUserResponse.setMessage("User managed successfully!!");
            userRepository.save(userToManage);
            return getUserResponse;
        } catch (Exception e) {
            getUserResponse.setStatusCode(500);
            getUserResponse.setMessage("Error managing user");
            return getUserResponse;
        }
    }

    @Override
    public GetUserResponse issueBookById(String bookTitle, String userName) {
        GetUserResponse getUserResponse = new GetUserResponse();
        try {
            Optional<Book> bookToIssue = bookRepository.findBookByTitle(bookTitle);
            Optional<User> userToIssue = userRepository.findUserByUserName(userName);

            if (bookToIssue.isEmpty() && userToIssue.isEmpty()) {
                getUserResponse.setStatusCode(404);
                getUserResponse.setMessage("Book and user with title " + bookTitle + " and " + userName + " not found");
                return getUserResponse;
            }
            Book book = bookToIssue.get();
            User user = userToIssue.get();
            if (!book.getStatus().equals(BookStatus.AVAILABLE) &&
                    !user.getUserMembershipType().equals(UserMembershipType.STUDENT)) {
                getUserResponse.setStatusCode(404);
                getUserResponse.setMessage("Book with title " + bookTitle + " not available, cannot be issued");
                System.out.println("User with username " + userName + " is not a student, cannot issue book");
                return getUserResponse;
            }
            bookToIssue.get().setStatus(BookStatus.AVAILABLE);
            getUserResponse.setStatusCode(200);
            getUserResponse.setMessage("Book issued successfully to user " + userName);
            getUserResponse.setData(bookToIssue.get());
            getUserResponse.setUser(user);
            return getUserResponse;
        } catch (Exception e) {
            getUserResponse.setStatusCode(500);
            getUserResponse.setMessage("Error issuing book");
            return getUserResponse;
        }
    }

    @Override
    public GetUserResponse getBookByTitle(String title) {
        GetUserResponse getUserResponse = new GetUserResponse();
        try {
            Optional<Book> bookToIssue = bookRepository.findBookByTitle(title);
            if (bookToIssue.isEmpty()) {
                getUserResponse.setStatusCode(404);
                getUserResponse.setMessage("Book with title " + title + " not found");
                return getUserResponse;
            }
            Book bookToGet = bookToIssue.get();
            getUserResponse.setStatusCode(200);
            getUserResponse.setMessage("Book received successfully");
            getUserResponse.setData(bookToGet);
            return getUserResponse;
        } catch (Exception e) {
            getUserResponse.setStatusCode(500);
            getUserResponse.setMessage("Error getting book");
            return getUserResponse;
        }
    }


    @Override
    public GetUserResponse checkFine(String userName) {
        GetUserResponse getUserResponse = new GetUserResponse();
        try {
            Optional<User> existingUser = userRepository.findUserByUserName(userName);
            if (existingUser.isEmpty()) {
                getUserResponse.setStatusCode(400);
                getUserResponse.setMessage("User with name " + userName + " not found");
                return getUserResponse;
            }
            List<Fine> unpaidFine = fineRepository.findByUserUserNameAndFineStatus(userName, FineStatus.UNPAID);
            if (unpaidFine.isEmpty()) {
                getUserResponse.setStatusCode(400);
                getUserResponse.setMessage("User with username " + userName + "  does not have unpaid fine");
                return getUserResponse;
            }

            double totalFine = unpaidFine.stream()
                    .mapToDouble(Fine::getAmount)
                    .sum();
            getUserResponse.setStatusCode(200);
            getUserResponse.setMessage("User with username " + userName + " has unpaid fine of " + totalFine);
            getUserResponse.setData(unpaidFine);
            return getUserResponse;
        } catch (Exception e) {
            getUserResponse.setStatusCode(500);
            getUserResponse.setMessage("Error checking fine");
            return getUserResponse;
        }
    }

    @Override
    public GetUserResponse organiseInventory(String category) {
        GetUserResponse getUserResponse = new GetUserResponse();
        try {
            Optional<LibraryCategory> libraryCategory = libraryCategoryRepository
                    .findLibraryCategoriesByCategoryName(category);
            if (libraryCategory.isEmpty()) {
                getUserResponse.setStatusCode(404);
                getUserResponse.setMessage("Category with name " + category + " not found");
                return getUserResponse;
            }
            LibraryCategory categoryToOrganise = libraryCategory.get();
            List<Book> organisedBooks = categoryToOrganise.getBooks().stream()
                    .sorted(Comparator.comparing(Book::getTitle))
                    .toList();
            categoryToOrganise.setBooks(organisedBooks);
            libraryCategoryRepository.save(categoryToOrganise);
            getUserResponse.setStatusCode(200);
            getUserResponse.setMessage("Category " + category + "inventory organized successfully");
            getUserResponse.setData(categoryToOrganise);
            return getUserResponse;
        } catch (Exception e) {
            e.printStackTrace();
            getUserResponse.setStatusCode(500);
            getUserResponse.setMessage("Error organising inventory");
            return getUserResponse;
        }
    }

    @Override
    public GetUserResponse calculateFine(Long userId, Long fineId, Long loanId) {
        GetUserResponse response = new GetUserResponse();
        // 1. Validate user
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("User with id " + userId + " not found"));
        // 2. Validate fine
        Fine fine = fineRepository.findById(fineId)
                .orElseThrow(() -> new RuntimeException("Fine with id " + fineId + " not found"));
        // 3. Validate loan
        Loan loan = loanRepository.findById(loanId)
                .orElseThrow(() -> new RuntimeException("Loan with id " + loanId + " not found"));
        // 4. Ensure fine belongs to user
        if (!fine.getUser().getId().equals(user.getId())) {
            response.setStatusCode(404);
            response.setMessage("This fine does not belong to this user");
            return response;
        }

        // 5. Determine overdue days
        LocalDate endDate = loan.getReturnDate() != null ? loan.getReturnDate() : LocalDate.now();

        long daysOverdue = DAYS.between(loan.getLoanDate(), endDate);

        if (daysOverdue <= 0) {
            response.setStatusCode(200);
            response.setMessage("No fine. Book is not overdue.");
            return response;
        }

        // 6. Calculate a fine amount (per day * days overdue)
        double fineAmount = fine.getAmount() * daysOverdue;

        // 7. Update the fine balance (never go negative)
        double newBalance = Math.max(0, fine.getAmount() + fineAmount);
        fine.setAmount(newBalance);
        fineRepository.save(fine);

        // 8. Response
        response.setStatusCode(200);
        response.setMessage("Fine calculated successfully");
        response.setData(fineAmount);
        return response;
    }
}
