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
 * Тесты API-метода DELETE api/user/id
 * Удаление пользователя
 */
@ExtendWith(UserExtensions.class)
@Epic("Тесты сервиса Пользователи (api/user)")
@Feature("Тесты API-метода DELETE api/user/id")
@DisplayName("Тесты метода Удаление пользователя DELETE api/user/id")
public class UserDeleteTest {
  @Inject
  private UsersServices usersServices;

  /*Позитивный тест. Проверка получения кода 200 при удалении пользователя,
  проверка отсутствия удаленного пользователя через API и через БД*/
  @Test
  @DisplayName("Позитивный тест удаления существующего пользователя")
  @Story("Удаление пользователя с получением кода 200")
  public void deleteUser200() {
    //создание данных для тестового пользователя
    UserRequestDto testUserData = usersServices.createUserTestData(usersServices.suffix());

    //создание тестового пользователя
    UserRootDto testUser = usersServices.addNewUser(testUserData, 201);
    usersServices.saveUser(testUser.getPayload().getUser().getId());

    //тестовое удаление тестового пользователя
    UserRootDto deletedUser = usersServices.deleteUserById(testUser.getPayload().getUser().getId(), 200);

    //проверка полученного ответа
    Allure.step("Проверка status=OK", () -> {
      Assertions.assertEquals("OK", deletedUser.getStatus()); });

    //проверка отсутствия тестового пользователя через API
    UserRootDto check = usersServices.getUserById(testUser.getPayload().getUser().getId(), 404);
    if (check.getStatus().equals("NOT_FOUND")) {
      usersServices.getUser();
    };

    //проверка отсутствия тестового пользователя через БД
    //Assertions.assertTrue(usersServices.userRemovedFromDbById(testUser.getPayload().getUser().getId()));
  }

  //Негативный тест. Проверка получения кода 404 при удалении пользователя
  @Test
  @DisplayName("Негативный тест удаления несуществующего пользователя")
  @Story("Удаление пользователя с получением кода 404")
  public void deleteUser404() {
    UserRootDto deletedUser = usersServices.deleteUserById("b7ed6f7d-330d-49ab-aa6e-b4393010a301", 404);

    //проверка полученного ответа
    Allure.step("Проверка status=NOT_FOUND", () -> {
      Assertions.assertEquals("NOT_FOUND", deletedUser.getStatus()); });
  }

  //Негативный тест. Проверка получения кода 500 при удалении пользователя
  @Test
  @DisplayName("Негативный тест удаления пользователя по неформатному ID")
  @Story("Удаление пользователя по неформатному ID с получением кода 500")
  public void deleteUser500() {
    UserRootDto deletedUser = usersServices.deleteUserById("Wrong-Format-of-User-Id", 500);

    //проверка полученного ответа
    Allure.step("Проверка status=INTERNAL_SERVER_ERROR", () -> {
      Assertions.assertEquals("INTERNAL_SERVER_ERROR", deletedUser.getStatus()); });
  }

}
