package dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Builder
//@Value
@Data
@NoArgsConstructor//(force = true)
@AllArgsConstructor
public class UserResponseDto {
  private String id;
  private String login;
  private String email;
  private FioDto fio;
}
