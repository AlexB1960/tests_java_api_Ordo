package dto;

import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class UserRequestDto {
  private UserCreateDto user; // <-- вот оно, поле "user"
}
