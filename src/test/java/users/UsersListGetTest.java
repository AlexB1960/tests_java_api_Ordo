package users;

import com.google.inject.Inject;
import dto.UserResponseDto;
import extensions.UserExtensions;
import io.qameta.allure.Epic;
import io.qameta.allure.Feature;
import io.qameta.allure.Story;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import services.UsersServices;
import java.util.List;

/**
 * Тесты API-метода GET api/user
 * Получение списка пользователей
 */
@ExtendWith(UserExtensions.class)
@Epic("Тесты сервиса Пользователи (api/user)")
@Feature("Тесты API-метода GET /api/user")
@DisplayName("Тесты метода Получение списка пользователей GET api/user")
public class UsersListGetTest {
  //private static final Log log = LogFactory.getLog(UsersListGetTest.class);
  @Inject
  private UsersServices usersServices;

  /*Позитивный тест. Проверка получения кода 200 при получении списка
  всех пользователей и валидация схемы getusersschema.json*/
  @Test
  @DisplayName("Позитивный тест получения списка всех пользователей")
  @Story("Получение списка всех пользователей с получением кода 200")
  public void getUsersList200() {
    List<UserResponseDto> users = usersServices.getAllUsers(1, 200);
    if (!users.isEmpty()) {
      users.forEach(x -> usersServices.assertGottenUser(x));
    } else {
      System.out.println("List of users is empty!");
    }
  }

  //Негативный тест. Проверка получения кода 400, если страница пользователей=0.
  @Test
  @DisplayName("Негативный тест получения списка всех пользователей")
  @Story("Запрос списка всех пользователей с получением кода 400")
  public void getUsersList400() {
    List<UserResponseDto> users = usersServices.getAllUsers(0, 400);
  }

}
