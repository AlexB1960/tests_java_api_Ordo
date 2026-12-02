package users;

import com.google.inject.Inject;
import dto.UserRequestDto;
import dto.UserRootDto;
import extensions.UserExtensions;
import io.qameta.allure.Allure;
import io.qameta.allure.Epic;
import io.qameta.allure.Feature;
import io.qameta.allure.Story;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import services.UsersServices;

/**
 * Тесты API-метода GET api/user/email/:email
 * Получение пользователя по email
 */
@ExtendWith(UserExtensions.class)
@Epic("Тесты сервиса Пользователи (api/user)")
@Feature("Тесты API-метода GET /api/user/email")
@DisplayName("Тесты метода Получение пользователя GET api/user/email")
public class UserGetByEmailTest {
  @Inject
  private UsersServices usersServices;

  /*Позитивный тест. Проверка получения кода 200 при получении пользователя,
  проверка структуры и данных полученного тестового пользователя*/
  @Test
  @DisplayName("Позитивный тест получения существующего пользователя по его Email")
  @Story("Получение пользователя по его Email с получением кода 200")
  public void getUserByEmail200() {
    //создание данных для тестового пользователя
    UserRequestDto testUserData = usersServices.createUserTestData(usersServices.suffix());

    //создание тестового пользователя
    UserRootDto testUser = usersServices.addNewUser(testUserData, 201);
    usersServices.saveUser(testUser.getPayload().getUser().getId());

    //запрос получения тестового пользователя по Email
    UserRootDto gottenUser = usersServices.getUserByEmail(testUser.getPayload().getUser().getEmail(), 200);

    //проверка полученной структуры и данных полученного тестового пользователя
    usersServices.assertGottenUser(gottenUser.getPayload().getUser());
    usersServices.assertGottenUserData(testUserData.getUser(), gottenUser.getPayload().getUser());
  }

  //Негативный тест. Проверка получения кода 404 по несуществующему Email
  @Test
  @DisplayName("Негативный тест получения пользователя по несуществующему Email")
  @Story("Получение пользователя по несуществующему Email с получением кода 404")
  public void getUserByEmail404() {
    //создание данных для тестового пользователя
    //UserRequestDto testUserData = usersServices.createUserTestData();
    //testUserData.getUser().setEmail("not@exits.email");

    //запрос получения тестового пользователя по несуществующему Email = not@exits.email
    UserRootDto gottenUser = usersServices.getUserByEmail("not@exits.email", 404);
  }

}
