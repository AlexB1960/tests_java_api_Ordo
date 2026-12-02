package dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Builder
@Data
//@NoArgsConstructor
@AllArgsConstructor
public class AuthLoginRequest {
  private String login;
  private String password;
}
