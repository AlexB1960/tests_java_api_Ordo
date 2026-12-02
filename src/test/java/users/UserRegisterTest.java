package users;

import com.google.inject.Inject;
import dto.*;
import extensions.UserExtensions;
import io.qameta.allure.Allure;
import io.qameta.allure.Epic;
import io.qameta.allure.Feature;
import io.qameta.allure.Story;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import services.UsersServices;
import java.util.List;

/**
 * Тесты API-метода GET api/user/register
 * Регистрация пользователя
 */
@ExtendWith(UserExtensions.class)
@Epic("Тесты сервиса Пользователи (api/user)")
@Feature("Тесты API-метода POST /api/user/register")
@DisplayName("Тесты метода Создание пользователя POST api/user/register")
public class UserRegisterTest {
  @Inject
  private UsersServices usersServices;

  /*Позитивные тесты. Проверка получения кода 200, проверка структуры и
  обновленных данных зарегистрированного тестового пользователя*/
  //@Disabled
  @DisplayName("Тест создания пользователя с позитивными данными")
  @ParameterizedTest(name = ": {0}")
  @CsvSource({
      "firstName = 1 знак, testLogin1p, testPassword1p, test1p@mail.ru, I, Ivanov, Ivanovich, 201",
      "firstName = любые знаки, testLogin2p, testPassword2p, test2p@mail.ru, qwertYйцукеН 0123 !№;%:?*()-_+=<>\\/|, Ivanov, Ivanovich, 201",
      "lastName = 1 знак, testLogin3p, testPassword3p, test3p@mail.ru, Ivan, I, Ivanovich, 201",
      "lastName = любые знаки, testLogin4p, testPassword4p, test4p@mail.ru, Ivan, qwertYйцукеН 0123 !№;%:?*()-_+=<>\\/|, Ivanovich, 201",
      "secondName = пустой, testLogin5p, testPassword5p, test5p@mail.ru, Ivan, Ivanov, '', 201",
      "secondName = любые знаки, testLogin6p, testPassword6p, test6p@mail.ru, Ivan, Ivanov, qwertYйцукеН 0123 !№;%:?*()-_+=<>\\/|, 201"
  })
  @Story("Позитивные тесты создания пользователя с получением кода 200")
  public void registerUserPositive(String note, String login, String pass, String email,
                              String firstName, String lastName, String secondName, Integer cod) {
    //создание данных для тестового пользователя
    login = (login + usersServices.suffix()).toLowerCase();
    email = usersServices.suffix() + email;
    pass = pass + usersServices.suffix();
    UserRequestDto testUserData = usersServices
        .createUserRegisterData(login, pass, email, firstName, lastName, secondName);

    //создание тестового пользователя
    UserRootDto testUser = usersServices.addNewUser(testUserData, cod);
    usersServices.saveUser(testUser.getPayload().getUser().getId());

    //запрос получения тестового пользователя по id
    UserRootDto gottenUser = usersServices.getUserById(testUser.getPayload().getUser().getId(), 200);

    //проверка полученной структуры и данных полученного тестового пользователя через API
    usersServices.assertGottenUser(gottenUser.getPayload().getUser());
    usersServices.assertGottenUserData(testUserData.getUser(), gottenUser.getPayload().getUser());

    //запрос получения из БД тестового пользователя по id
    UserCreateDto dbUser = usersServices.getExistedUserInDb(testUser.getPayload().getUser().getId());

    //проверка через БД актуальных данных тестового пользователя
    usersServices.assertGottenUserDataDB(gottenUser, dbUser);
  }

  /*Негативные тесты. Проверка получения кода 400 для негативных данных*/
  //@Disabled
  @DisplayName("Тест создания пользователя с негативными данными")
  @ParameterizedTest(name = ": {0}")
  @CsvSource({
      "Невалидный login=Логин, Логин, testPassword1n, test1n@mail.ru, Ivan, Ivanov, Ivanovich, 400",
      "Невалидный login=пустой, '', testPassword2n, test2n@mail.ru, Ivan, Ivanov, Ivanovich, 400",
      "Невалидный login=пробел, ' ', testPassword3n, test3n@mail.ru, Ivan, Ivanov, Ivanovich, 400",
      "Невалидный password=пустой, testLogin4n, '', test4n@mail.ru, Ivan, Ivanov, Ivanovich, 400",
      "Невалидный password=пробел, testLogin5n, ' ', test5n@mail.ru, Ivan, Ivanov, Ivanovich, 400",
      "Невалидный email=пустой, testLogin6n, testPassword6n, '', Ivan, Ivanov, Ivanovich, 400",
      "Невалидный email=пробел, testLogin7n, testPassword7n, ' ', Ivan, Ivanov, Ivanovich, 400",
      "Невалидный email=test, testLogin8n, testPassword8n, 'test', Ivan, Ivanov, Ivanovich, 400",
      "Невалидный email=mail.ru, testLogin9n, testPassword9n, mail.ru, Ivan, Ivanov, Ivanovich, 400",
      "Невалидный email=@.ru, testLogin10n, testPassword10n, @.ru, Ivan, Ivanov, Ivanovich, 400",
      "Невалидный firstName = пустой, testLogin11n, testPassword11n, test11n@mail.ru, '', Ivanov, Ivanovich, 400",
      "Невалидный firstName = пробел, testLogin12n, testPassword12n, test12n@mail.ru, ' ', Ivanov, Ivanovich, 400",
      "Невалидный lastName = пустой, testLogin13n, testPassword13n, test13n@mail.ru, Ivan, '', Ivanovich, 400",
      "Невалидный lastName = пробел, testLogin14n, testPassword14n, test14n@mail.ru, Ivan, ' ', Ivanovich, 400"
  })
  @Story("Негативные тесты создания пользователя с получением кода 400")
  public void registerUserNegative(String note, String login, String pass, String email,
                              String firstName, String lastName, String secondName, Integer cod) {
    //создание данных для тестового пользователя
    UserRequestDto testUserData = usersServices
        .createUserRegisterData(login,
            pass, email, firstName, lastName, secondName);

    //попытка создания тестового пользователя
    UserRootDto testUser = usersServices.addNewUser(testUserData, cod);

    if (testUser.getStatus().equals("CREATED")) {//BAD_REQUEST
      System.out.println(note);
      usersServices.saveUser(testUser.getPayload().getUser().getId());
    }
  }

  /*Негативный тест. Проверка получения кода 404 при попытке
   регистрации нового пользователя с существующим логином */
  @Test
  @DisplayName("Негативный тест создания пользователя с существующим Login")
  @Story("Создание пользователя с существующим Login с получением кода 404")
  public void registerUser400ExistedLogin() {
    //получение списка всех пользователей
    List<UserResponseDto> users = usersServices.getAllUsers(1, 200);
    if (!users.isEmpty()) {
      String oldLogin = users.getFirst().getLogin();
      //создание данных с существующим логином для тестового пользователя
      UserRequestDto testUserData = usersServices.createUserTestData(usersServices.suffix());
      testUserData.getUser().setLogin(oldLogin);

      //попытка создания тестового пользователя
      UserRootDto testUser = usersServices.addNewUser(testUserData, 400);
      if (testUser.getStatus().equals("CREATED")) {
        usersServices.saveUser(testUser.getPayload().getUser().getId());
      }
    } else {
      System.out.println("List of users is empty!");

      //создание данных для нового пользователя
      UserRequestDto testUserData = usersServices.createUserTestData(usersServices.suffix());

      //создание нового пользователя
      UserRootDto testUser = usersServices.addNewUser(testUserData, 201);
      usersServices.saveUser(testUser.getPayload().getUser().getId());

      String oldLogin = testUser.getPayload().getUser().getLogin();
      //создание данных с существующим login для тестового пользователя
      UserRequestDto testLoginUserData = usersServices.createUserTestData(usersServices.suffix());
      testLoginUserData.getUser().setLogin(oldLogin);

      //попытка создания тестового пользователя
      UserRootDto testLoginUser = usersServices.addNewUser(testLoginUserData, 400);
      if (testLoginUser.getStatus().equals("CREATED")) {
        usersServices.saveUser(testLoginUser.getPayload().getUser().getId());
      }
    }
  }

  /*Негативный тест. Проверка получения кода 404 при попытке
   регистрации нового пользователя с существующим email */
  @Test
  @DisplayName("Негативный тест создания пользователя с существующим Email")
  @Story("Создание пользователя с существующим Email с получением кода 404")
  public void registerUser400ExistedEmail() {
    //получение списка всех пользователей
    List<UserResponseDto> users = usersServices.getAllUsers(1, 200);
    if (!users.isEmpty()) {
      String oldEmail = users.getFirst().getEmail();
      //создание данных с существующим email для тестового пользователя
      UserRequestDto testUserData = usersServices.createUserTestData(usersServices.suffix());
      testUserData.getUser().setEmail(oldEmail);

      //попытка создания тестового пользователя
      UserRootDto testUser = usersServices.addNewUser(testUserData, 400);
      if (testUser.getStatus().equals("CREATED")) {
        usersServices.saveUser(testUser.getPayload().getUser().getId());
      }
    } else {
      System.out.println("List of users is empty!");

      //создание данных для нового пользователя
      UserRequestDto testUserData = usersServices.createUserTestData(usersServices.suffix());

      //создание нового пользователя
      UserRootDto testUser = usersServices.addNewUser(testUserData, 201);
      usersServices.saveUser(testUser.getPayload().getUser().getId());

      String oldEmail = testUser.getPayload().getUser().getEmail();
      //создание данных с существующим email для тестового пользователя
      UserRequestDto testEmailUserData = usersServices.createUserTestData(usersServices.suffix());
      testEmailUserData.getUser().setEmail(oldEmail);

      //попытка создания тестового пользователя
      UserRootDto testEmailUser = usersServices.addNewUser(testEmailUserData, 400);
      if (testEmailUser.getStatus().equals("CREATED")) {
        usersServices.saveUser(testEmailUser.getPayload().getUser().getId());
      }
    }
  }

}
