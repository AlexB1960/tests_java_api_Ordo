package users;

import com.google.inject.Inject;
import dto.UserRequestDto;
import dto.UserRootDto;
import extensions.UserExtensions;
import io.qameta.allure.Epic;
import io.qameta.allure.Feature;
import io.qameta.allure.Story;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import services.UsersServices;

/**
 * Тесты API-метода GET api/user/:id
 * Получение пользователя по id
 */
@ExtendWith(UserExtensions.class)
@Epic("Тесты сервиса Пользователи (api/user)")
@Feature("Тесты API-метода GET /api/user/id")
@DisplayName("Тесты метода Получение пользователя GET api/user/id")
public class UserGetByIdTest {
  @Inject
  private UsersServices usersServices;

  /*Позитивный тест. Проверка получения кода 200 при получении пользователя,
  проверка структуры и данных полученного тестового пользователя*/
  @Test
  @DisplayName("Позитивный тест получения существующего пользователя по его ID")
  @Story("Получение пользователя по его ID с получением кода 200")
  public void getUserById200() {
    //создание данных для тестового пользователя
    UserRequestDto testUserData = usersServices.createUserTestData(usersServices.suffix());

    //создание тестового пользователя
    UserRootDto testUser = usersServices.addNewUser(testUserData, 201);
    usersServices.saveUser(testUser.getPayload().getUser().getId());

    //запрос получения тестового пользователя по id
    UserRootDto gottenUser = usersServices.getUserById(testUser.getPayload().getUser().getId(), 200);

    //проверка полученной структуры и данных полученного тестового пользователя
    usersServices.assertGottenUser(gottenUser.getPayload().getUser());
    usersServices.assertGottenUserData(testUserData.getUser(), gottenUser.getPayload().getUser());
  }

  //Негативный тест. Проверка получения кода 404 по несуществующему ID
  @Test
  @DisplayName("Негативный тест получения пользователя по несуществующему ID")
  @Story("Получение пользователя по несуществующему ID с получением кода 404")
  public void getUserById404() {
    //запрос получения тестового пользователя по несуществующему id
    UserRootDto gottenUser = usersServices.getUserById("d052d4de-1918-45bf-816d-b2341fed8c6f", 404);
  }

  //Негативный тест. Проверка получения кода 500 по неформатному ID
  @Test
  @DisplayName("Негативный тест получения пользователя по неформатному ID")
  @Story("Получение пользователя по неформатному ID с получением кода 500")
  public void getUserById500() {
    //запрос получения тестового пользователя по id неверного формата
    UserRootDto gottenUser = usersServices.getUserById("Wrong-Format-of-User-Id", 500);
  }

}
