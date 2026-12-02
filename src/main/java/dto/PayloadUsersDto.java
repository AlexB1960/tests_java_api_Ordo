package dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.util.ArrayList;

@Builder
//@Value
@Data
@NoArgsConstructor
@AllArgsConstructor
public class PayloadUsersDto {
  private int page;
  private int totalPages; //pageCount
  private int pageSize; //countOnPage
  private ArrayList<UserResponseDto> users;
}
