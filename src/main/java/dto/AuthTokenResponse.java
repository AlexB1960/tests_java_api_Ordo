package dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

//@Builder
@Data
@NoArgsConstructor
@AllArgsConstructor
public class AuthTokenResponse {
  private String message;
  private String status;
  private AuthPayload payload;
}
