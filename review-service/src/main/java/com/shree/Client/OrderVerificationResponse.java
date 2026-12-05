
package com.shree.Client;

import lombok.Data;

@Data
public class OrderVerificationResponse {

    private Long id;
    private String userEmail;
    private String status;
}
