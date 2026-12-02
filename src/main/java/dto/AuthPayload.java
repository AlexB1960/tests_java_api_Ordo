package dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

//@Builder
@Data
@NoArgsConstructor
@AllArgsConstructor
public class AuthPayload {
  private AuthAccessToken accessToken;
  private AuthRefreshToken refreshToken;
}
