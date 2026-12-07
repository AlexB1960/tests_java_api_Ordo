package auth;

import com.google.inject.Inject;
import dto.AuthLoginRequest;
import dto.AuthTokenResponse;
import dto.UserRequestDto;
import dto.UserRootDto;
import extensions.UserExtensions;
import io.qameta.allure.Allure;
import io.qameta.allure.Epic;
import io.qameta.allure.Feature;
import io.qameta.allure.Story;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Disabled;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import services.UsersServices;

/**
 * Тесты API-метода POST api/auth/login
 * Вход в систему
 */
@ExtendWith(UserExtensions.class)
@Epic("Тесты сервиса Аутентификация (api/auth)")
@Feature("Тесты API-метода POST /api/auth/login")
@DisplayName("Тесты метода Вход в систему POST api/auth/login")
public class AuthLoginTest {
  @Inject
  private UsersServices usersServices;

  @Disabled
  /*Позитивный тест. Проверка получения кода 200 при входе в систему,
  проверка получения accessToken и refreshToken */
  @Test
  @DisplayName("Позитивный тест входа в систему")
  @Story("Вход в систему с получением токенов (код 200)")
  public void authLogin200() {
    //создание данных для тестового пользователя
    String suffix = usersServices.suffix();
    UserRequestDto testUserData = usersServices.createUserTestData(suffix);

    //создание тестового пользователя
    UserRootDto testUser = usersServices.addNewUser(testUserData, 201);
    usersServices.saveUser(testUser.getPayload().getUser().getId());

    //изменение в БД статуса тестового пользователя на ACTIVE
    usersServices.changeUserStatusById(testUser.getPayload().getUser().getId(), "ACTIVE");

    //создание данных для входа в систему
    AuthLoginRequest authLoginData = usersServices.createAuthLoginData(testUser
        .getPayload().getUser().getLogin(), "javaPass" + suffix);

    //вход в систему тестового пользователя, проверка получения токенов
    AuthTokenResponse tokenResponse = usersServices.userLogin(authLoginData, 200);
    Allure.step("Проверка accessToken is not NULL", () -> {
      Assertions.assertNotNull(tokenResponse.getPayload().getAccessToken()); });
    Allure.step("Проверка refreshToken is not NULL", () -> {
      Assertions.assertNotNull(tokenResponse.getPayload().getRefreshToken()); });
  }

  //Негативный тест получения кода 401 при входе в систему с неверным логином и паролем
  @Test
  @DisplayName("Негативный тест входа в систему (401)")
  @Story("Вход в систему с неверным логином и паролем (код 401)")
  public void authLogin401() {
    //создание невалидных данных для входа в систему
    AuthLoginRequest authLoginData = usersServices.createAuthLoginData("wrongLogin", "wrongPassword");

    //Попытка входа в систему с невалидными данными и проверка ответа
    AuthTokenResponse tokenResponse = usersServices.userLogin(authLoginData, 401);
    Allure.step("Проверка status=UNAUTHORIZED", () -> {
      Assertions.assertEquals("UNAUTHORIZED", tokenResponse.getStatus()); });
    Allure.step("Проверка message=Invalid login or password", () -> {
      Assertions.assertEquals("Invalid login or password", tokenResponse.getMessage()); });
  }

  //Негативный тест получения кода 403 при входе в систему со статусом INACTIVE
  @Test
  @DisplayName("Негативный тест входа в систему (INACTIVE 403)")
  @Story("Вход в систему с неверным статусом INACTIVE (код 403)")
  public void authLogin403_Inactive() {
    //создание данных для тестового пользователя
    String suffix = usersServices.suffix();
    UserRequestDto testUserData = usersServices.createUserTestData(suffix);

    //создание тестового пользователя
    UserRootDto testUser = usersServices.addNewUser(testUserData, 201);
    usersServices.saveUser(testUser.getPayload().getUser().getId());

    //создание данных для входа в систему
    AuthLoginRequest authLoginData = usersServices.createAuthLoginData(testUser
        .getPayload().getUser().getLogin(), "javaPass" + suffix);

    //Попытка входа в систему тестового пользователя со статусом INACTIVE и проверка ответа
    AuthTokenResponse tokenResponse = usersServices.userLogin(authLoginData, 403);
    Allure.step("Проверка status=FORBIDDEN", () -> {
      Assertions.assertEquals("FORBIDDEN", tokenResponse.getStatus()); });
    Allure.step("Проверка message=Forbidden: User account is not active", () -> {
      Assertions.assertEquals("Forbidden: User account is not active", tokenResponse.getMessage()); });
  }

  @Disabled
  //Негативный тест получения кода 403 при входе в систему со статусом BANNED
  @Test
  @DisplayName("Негативный тест входа в систему (BANNED 403)")
  @Story("Вход в систему с неверным статусом BANNED (код 403)")
  public void authLogin403_Banned() {
    //создание данных для тестового пользователя
    String suffix = usersServices.suffix();
    UserRequestDto testUserData = usersServices.createUserTestData(suffix);

    //создание тестового пользователя
    UserRootDto testUser = usersServices.addNewUser(testUserData, 201);
    usersServices.saveUser(testUser.getPayload().getUser().getId());

    //изменение в БД статуса тестового пользователя на BANNED
    usersServices.changeUserStatusById(testUser.getPayload().getUser().getId(), "BANNED");

    //создание данных для входа в систему
    AuthLoginRequest authLoginData = usersServices.createAuthLoginData(testUser
        .getPayload().getUser().getLogin(), "javaPass" + suffix);

    //Попытка входа в систему тестового пользователя со статусом INACTIVE и проверка ответа
    AuthTokenResponse tokenResponse = usersServices.userLogin(authLoginData, 403);
    Allure.step("Проверка status=FORBIDDEN", () -> {
      Assertions.assertEquals("FORBIDDEN", tokenResponse.getStatus()); });
    Allure.step("Проверка message=Forbidden: User account is banned", () -> {
      Assertions.assertEquals("Forbidden: User account is banned", tokenResponse.getMessage()); });
  }

}
