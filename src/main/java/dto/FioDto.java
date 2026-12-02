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
public class FioDto {
  private String firstName;
  private String lastName;
  private String middleName;
}

/*
public class Root{
  public UserDto user;
}*/
