package users;

import com.google.inject.Inject;
import dto.UserCreateDto;
import dto.UserRequestDto;
import dto.UserRootDto;
import extensions.UserExtensions;
import io.qameta.allure.Epic;
import io.qameta.allure.Feature;
import io.qameta.allure.Story;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import services.UsersServices;
import java.sql.ResultSet;

/**
 * Тесты API-метода PATCH api/user/id
 * Обновление данных пользователя по id
 */
@ExtendWith(UserExtensions.class)
@Epic("Тесты сервиса Пользователи (api/user)")
@Feature("Тесты API-метода PATCH /api/user/id")
@DisplayName("Тесты метода Обновление данных пользователя PATCH api/user/id")
public class UserPatchTest {
  @Inject
  private UsersServices usersServices;

  /*Позитивный тест. Проверка получения кода 200 при обновлении пользователя,
  проверка структуры и обновленных данных полученного тестового пользователя*/
  @Test
  @DisplayName("Позитивный тест обновления данных пользователя по его ID")
  @Story("Обновление данных пользователя по его ID с получением кода 200")
  public void patchUser200() {
    //создание данных для тестового пользователя
    UserRequestDto testUserData = usersServices.createUserTestData(usersServices.suffix());

    //создание тестового пользователя
    UserRootDto testUser = usersServices.addNewUser(testUserData, 201);
    usersServices.saveUser(testUser.getPayload().getUser().getId());

    //создание данных для обновления тестового пользователя
    UserCreateDto updatedUserData = usersServices.createUserUpdateData("ChangedPassword",
        "ChangedFirstName", "ChangedLastName", "ChangedSecondtName");

    //запрос обновления данных тестового пользователя
    UserRootDto updatedUser = usersServices.updateUser(testUser.getPayload()
        .getUser().getId(), updatedUserData, 200);

    //запрос получения тестового пользователя по id
    UserRootDto gottenUser = usersServices.getUserById(testUser.getPayload()
        .getUser().getId(), 200);

    //проверка через API полученной структуры и обновленных данных ФИО тестового пользователя
    usersServices.assertGottenUser(gottenUser.getPayload().getUser());
    usersServices.assertGottenUserFio(updatedUserData,
        gottenUser.getPayload().getUser());

    //запрос получения из БД тестового пользователя по id
    //UserCreateDto dbUser = usersServices.getExistedUserInDb(testUser.getPayload().getUser().getId());

    //проверка через БД обновленных данных ФИО тестового пользователя
    //usersServices.assertGottenUserFioDB(updatedUserData, dbUser);
  }

  /*Негативный тест. Проверки получения кода 400 для пустых полей
  FirstName, LastName и Password */
  @DisplayName("Негативный тест обновления пустыми данными FirstName, LastName и Password пользователя")
  @ParameterizedTest
  @CsvSource({
      "ChangedPassword, '', ChangedLastName, ChangedSecondName",
      "ChangedPassword, ChangedFirstName, '', ChangedSecondName",
      "'', ChangedFirstName, ChangedLastName, ChangedSecondName"
  })
  @Story("Обновление пустыми данными FirstName, LastName и Password пользователя с получением кода 400")
  public void patchUser400(String pass, String name, String surname, String name2) {
    //создание данных для тестового пользователя
    UserRequestDto testUserData = usersServices.createUserTestData(usersServices.suffix());

    //создание тестового пользователя
    UserRootDto testUser = usersServices.addNewUser(testUserData, 201);
    usersServices.saveUser(testUser.getPayload().getUser().getId());

    //создание данных для обновления тестового пользователя
    UserCreateDto updatedUserData = usersServices.createUserUpdateData(pass,
        name, surname, name2);

    //запрос обновления данных тестового пользователя
    UserRootDto updatedUser = usersServices.updateUser(testUser.getPayload()
        .getUser().getId(), updatedUserData, 400);
  }

  /*Негативный тест. Проверка получения кода 404 при обновлении
  данных несуществующего пользователя */
  @Test
  @DisplayName("Негативный тест обновления данных пользователя по несуществующему ID")
  @Story("Обновление данных пользователя по несуществующему ID с получением кода 404")
  public void patchUser404() {
    //создание данных для обновления тестового пользователя
    UserCreateDto updatedUserData = usersServices.createUserUpdateData("ChangedPassword",
        "ChangedFirstName", "ChangedLastName", "ChangedSecondtName");

    //запрос обновления данных несуществующего тестового пользователя
    UserRootDto updatedUser = usersServices.updateUser("d052d4de-1918-45bf-816d-b2341fed8c6f",
        updatedUserData, 404);
  }

  //Негативный тест. Проверка получения кода 500 по неформатному ID
  @Test
  @DisplayName("Негативный тест обновления данных пользователя по неформатному ID")
  @Story("Обновление данных пользователя по неформатному ID с получением кода 500")
  public void patchUser500() {
    //создание данных для обновления тестового пользователя
    UserCreateDto updatedUserData = usersServices.createUserUpdateData("ChangedPassword",
        "ChangedFirstName", "ChangedLastName", "ChangedSecondtName");

    //запрос обновления данных тестового пользователя по id неверного формата
    UserRootDto updatedUser = usersServices.updateUser("Wrong-Format-of-User-Id",
        updatedUserData, 500);
  }

}
