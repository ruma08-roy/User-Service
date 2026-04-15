package com.ums.user.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;
@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class UserWithOrdersResponse {
    private Long id;
    private String name;
    private String email;
    private List<OrderResponse> orders;
}
