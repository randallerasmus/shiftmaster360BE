package za.co.byteservices.shiftmaster360be.dto;

import lombok.Data;

@Data
public class LoginRequestDto {
    private String usernameOrEmail;
    private String password;
}
