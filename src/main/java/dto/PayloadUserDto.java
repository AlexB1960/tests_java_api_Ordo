package dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Builder
//@Value
@Data
@NoArgsConstructor
@AllArgsConstructor
public class PayloadUserDto {
  private UserResponseDto user;
}
