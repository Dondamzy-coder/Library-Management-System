package com.codewithdondamzy.librarymanagementsystem.service;

import com.codewithdondamzy.librarymanagementsystem.dtos.Request.CreateUserLoginRequest;
import com.codewithdondamzy.librarymanagementsystem.dtos.Request.CreateUserRequest;
import com.codewithdondamzy.librarymanagementsystem.dtos.Response.CreateUserResponse;
import com.codewithdondamzy.librarymanagementsystem.dtos.Response.DeleteUserResponse;
import com.codewithdondamzy.librarymanagementsystem.dtos.Response.GetUserResponse;
import com.codewithdondamzy.librarymanagementsystem.dtos.Response.UpdateUserResponse;
import com.codewithdondamzy.librarymanagementsystem.models.Book;
import com.codewithdondamzy.librarymanagementsystem.models.Loan;
import com.codewithdondamzy.librarymanagementsystem.models.User;
import com.codewithdondamzy.librarymanagementsystem.repository.BookRepository;
import com.codewithdondamzy.librarymanagementsystem.repository.LoanRepository;
import com.codewithdondamzy.librarymanagementsystem.repository.UserRepository;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

@Service
public class UserServiceImpl implements UserService {
    private final UserRepository userRepository;
    private final BookRepository bookRepository;
    private final LoanRepository loanRepository;

    public UserServiceImpl(UserRepository userRepository, BookRepository bookRepository,LoanRepository loanRepository) {
        this.userRepository = userRepository;
        this.bookRepository = bookRepository;
        this.loanRepository = loanRepository;
    }

    @Override
    public CreateUserResponse createUser(CreateUserRequest createUserRequest) {
        CreateUserResponse createUserResponse = new CreateUserResponse();
        Optional<User> userToCreate =
                userRepository.findUserByEmailAddress(createUserRequest.getEmailAddress());
        if(userToCreate.isPresent()) {
            createUserResponse.setStatusCode(404);
            createUserResponse.setMessage("User with this email address already exists");
            return createUserResponse;
        }
        User user = new User();
        user.setFirstName(createUserRequest.getFirstName());
        user.setLastName(createUserRequest.getLastName());
        user.setEmailAddress(createUserRequest.getEmailAddress());
        user.setPhoneNumber(createUserRequest.getPhoneNumber());
        userRepository.save(user);
        createUserResponse.setStatusCode(200);
        createUserResponse.setMessage("User added successfully");
        createUserResponse.setUser(user);
        return createUserResponse;
    }

    @Override
    public CreateUserResponse userLogin(CreateUserLoginRequest createUserLoginRequest) {
        CreateUserResponse createUserResponse = new CreateUserResponse();
        try {
            Optional<User> user = userRepository.findUserByEmailAddress(createUserLoginRequest.getEmail());
            if (user.isEmpty()) {
                createUserResponse.setStatusCode(404);
                createUserResponse.setMessage("User with this email not found");
            }
            User userToLogin = user.get();
            if(!createUserLoginRequest.getPassword().equals(userToLogin.getPassword())) {
                createUserResponse.setStatusCode(400);
                createUserResponse.setMessage("Invalid password try again!");
            }
            userRepository.save(userToLogin);
            createUserResponse.setStatusCode(200);
            createUserResponse.setMessage("Login Successful!");
        } catch (IllegalArgumentException e) {
            createUserResponse.setStatusCode(500);
            createUserResponse.setMessage("Invalid response try again!");
        }
        return null;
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
        userRepository.save(userToGet);
        getUserResponse.setStatusCode(200);
        getUserResponse.setMessage("User found successfully");
        getUserResponse.setUser(userToGet);
        return getUserResponse;
    }

    @Override
    public UpdateUserResponse updateUser(CreateUserRequest createUserRequest, Long id) {
        UpdateUserResponse updateUserResponse = new UpdateUserResponse();
        Optional<User> existingUser = userRepository.findById(id);
        if (existingUser.isEmpty()) {
            updateUserResponse.setStatusCode(404);
            updateUserResponse.setMessage("User not found");
            return updateUserResponse;
        }
        User userToUpdate = existingUser.get();
        userToUpdate.setFirstName(createUserRequest.getFirstName());
        userToUpdate.setLastName(createUserRequest.getLastName());
        userToUpdate.setEmailAddress(createUserRequest.getEmailAddress());
        userToUpdate.setPhoneNumber(createUserRequest.getPhoneNumber());
        userRepository.save(userToUpdate);
        updateUserResponse.setStatusCode(200);
        return updateUserResponse;
    }

    @Override
    public DeleteUserResponse deleteUser(Long id) {
        DeleteUserResponse deleteUserResponse = new DeleteUserResponse();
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
    }

    @Override
    public GetUserResponse getAllUsers() {
        GetUserResponse getUserResponse = new GetUserResponse();
        try {
            List<User> users = userRepository.findAll();
            userRepository.saveAll(users);
            getUserResponse.setStatusCode(200);
            getUserResponse.setMessage("Users found successfully");
            return getUserResponse;
        } catch (Exception e) {
            getUserResponse.setStatusCode(404);
            getUserResponse.setMessage("Users not found");
        }
        return getUserResponse;
    }

    @Override
    public GetUserResponse borrowBookById(Long id) {
        GetUserResponse getUserResponse = new GetUserResponse();
        Optional<Book> existingBook = bookRepository.findById(id);
        if (existingBook.isEmpty()) {
            getUserResponse.setStatusCode(404);
            getUserResponse.setMessage("Book not found");
            return getUserResponse;
        }
        Book bookToBorrow = existingBook.get();
        if (!bookToBorrow.isAvailable()) {
            getUserResponse.setStatusCode(400);
            getUserResponse.setMessage("Book borrowed already");
            return getUserResponse;
        }
        bookToBorrow.setAvailable(false);
        bookRepository.save(bookToBorrow);
        getUserResponse.setStatusCode(200);
        getUserResponse.setMessage("Book borrowed successfully");
        return getUserResponse;
    }

    @Override
    public GetUserResponse returnBookById(Long id) {
        GetUserResponse getUserResponse = new GetUserResponse();
        Optional<Book> existingBook = bookRepository.findById(id);
        if (existingBook.isEmpty()) {
            getUserResponse.setStatusCode(404);
            getUserResponse.setMessage("Book not found");
            return getUserResponse;
        }
        Book bookToReturn = existingBook.get();
        bookRepository.save(bookToReturn);
        getUserResponse.setStatusCode(200);
        getUserResponse.setMessage("Book returned successfully");
        return getUserResponse;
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
            getUserResponse.setBooks(availableBooks);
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
            getUserResponse.setBooks(book);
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
            createUserResponse.setUser(userToGet);
            return createUserResponse;
        } catch (Exception e) {
            createUserResponse.setStatusCode(400);
            createUserResponse.setMessage("Invalid email address");
            return createUserResponse;
        }
    }

    @Override
    public GetUserResponse viewBorrowingHistory(Long userId) {
        GetUserResponse getUserResponse = new GetUserResponse();
        Optional<User> user = userRepository.findUserById(userId);
        if(user.isEmpty()) {
            getUserResponse.setStatusCode(404);
            getUserResponse.setMessage("User with id " + userId + " borrow history not found");
        }
        List<String> history = new ArrayList<>();
        for (Book book : user.get().getBrowsingHistory()) {
            history.add(book.getTitle());  // pick only the title of the book
        }
        getUserResponse.setStatusCode(200);
        getUserResponse.setMessage("User borrowing history updated successfully");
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
    public GetUserResponse payFine(Long id,Double fineAmount) {
        GetUserResponse getUserResponse = new GetUserResponse();
        Optional<User> existingUser = userRepository.findById(id);
        if(!(existingUser.isPresent() && existingUser.get().getFineAmount() >= fineAmount)) {
            getUserResponse.setStatusCode(400);
            getUserResponse.setMessage("Insufficient fine amount!");
            return getUserResponse;
        }
        User userFine = existingUser.get();
        getUserResponse.setStatusCode(200);
        getUserResponse.setMessage("Fine paid successfully");
        getUserResponse.setUser(userFine);
        return getUserResponse;
    }
}