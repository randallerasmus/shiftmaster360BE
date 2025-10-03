package za.co.byteservices.shiftmaster360be.dto;

import lombok.Data;

@Data
public class TokenRefreshResponseDto {
    private String accessToken;
    private String tokenType = "Bearer";
}
