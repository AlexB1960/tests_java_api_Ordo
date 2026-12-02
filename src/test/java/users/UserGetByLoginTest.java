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
 * Тесты API-метода GET api/user/login/:login
 * Получение пользователя по login
 */
@ExtendWith(UserExtensions.class)
@Epic("Тесты сервиса Пользователи (api/user)")
@Feature("Тесты API-метода GET /api/user/login")
@DisplayName("Тесты метода Получение пользователя GET api/user/login")
public class UserGetByLoginTest {
  @Inject
  private UsersServices usersServices;

  /*Позитивный тест. Проверка получения кода 200 при получении пользователя,
  проверка структуры и данных полученного тестового пользователя*/
  @Test
  @DisplayName("Позитивный тест получения существующего пользователя по его Login")
  @Story("Получение пользователя по его Login с получением кода 200")
  public void getUserByLogin200() {
    //создание данных для тестового пользователя
    UserRequestDto testUserData = usersServices.createUserTestData(usersServices.suffix());

    //создание тестового пользователя
    UserRootDto testUser = usersServices.addNewUser(testUserData, 201);
    usersServices.saveUser(testUser.getPayload().getUser().getId());

    //запрос получения тестового пользователя по login
    UserRootDto gottenUser = usersServices.getUserByLogin(testUser.getPayload().getUser().getLogin(), 200);

    //проверка полученной структуры и данных полученного тестового пользователя
    usersServices.assertGottenUser(gottenUser.getPayload().getUser());
    usersServices.assertGottenUserData(testUserData.getUser(), gottenUser.getPayload().getUser());
  }

  //Негативный тест. Проверка получения кода 404 по несуществующему Login
  @Test
  @DisplayName("Негативный тест получения пользователя по несуществующему Login")
  @Story("Получение пользователя по несуществующему Login с получением кода 404")
  public void getUserByLogin404() {
    UserRootDto gottenUser = usersServices.getUserByLogin("Not-Exists-Login", 404);
  }

}
