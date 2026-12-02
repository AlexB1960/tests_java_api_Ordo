package users;

import com.google.inject.Inject;
import dto.FioDto;
import dto.UserCreateDto;
import dto.UserRequestDto;
import dto.UserRootDto;
import extensions.UserExtensions;
import org.junit.jupiter.api.extension.ExtendWith;
import services.UsersServices;

@ExtendWith(UserExtensions.class)
public class MyTest {
  @Inject
  private UsersServices usersServices;


  public void testTest() {
    UserRequestDto myTestData = UserRequestDto.builder()
        .user(UserCreateDto.builder()
            .login("sarita8747keebler2")
            .password("javaPass")
            .email("test@mail.ru")
            //.fio(usersServices.setFio("testName", "testLastname", "testSecondname"))
            .fio(FioDto.builder() // Используем билдер напрямую, без лишнего метода-обертки
                .firstName("testName")
                .lastName("testLastname")
                .middleName("testSecondname")
                .build())
            .build())
        .build();

    //создание тестового пользователя
    UserRootDto testUser = usersServices.addNewUser(myTestData, 201);
    usersServices.saveUser(testUser.getPayload().getUser().getId());
  }
}
