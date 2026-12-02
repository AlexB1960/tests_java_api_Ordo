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
public class UserRootDto {
  private String message;
  private String status;
  private PayloadUserDto payload;
}
