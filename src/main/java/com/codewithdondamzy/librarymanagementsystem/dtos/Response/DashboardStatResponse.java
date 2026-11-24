package com.codewithdondamzy.librarymanagementsystem.dtos.Response;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class DashboardStatResponse {
    private long totalBooks;
    private long totalUsers;
    private long borrowedBooks;
    private long overdueBooks;


}
