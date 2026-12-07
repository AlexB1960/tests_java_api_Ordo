package auth;

import com.google.inject.Inject;
import dto.*;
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
 * Тесты API-метода POST api/auth/refresh
 * Обновление пары токенов
 */
@ExtendWith(UserExtensions.class)
@Epic("Тесты сервиса Аутентификация (api/auth)")
@Feature("Тесты API-метода POST /api/auth/refresh")
@DisplayName("Тесты метода Обновление пары токенов POST api/auth/refresh")
public class AuthRenewTokensTest {
  @Inject
  private UsersServices usersServices;

  @Disabled
  /*Позитивный тест получения кода 200 при обновлении пары токенов*/
  @Test
  @DisplayName("Позитивный тест обновления пары токенов")
  @Story("Обновление пары токенов (код 200)")
  public void renewTokens200() {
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

    //вход в систему тестового пользователя, получение refresh-токена
    AuthTokenResponse tokenResponse = usersServices.userLogin(authLoginData, 200);
    AuthRefreshToken refToken = tokenResponse.getPayload().getRefreshToken();

    //создание данных для обновления пары токенов
    AuthLogoutRequest refreshData = usersServices.createAuthLogoutData(refToken);

    //Обновление пары токенов, проверка получения токенов и кода 200
    usersServices.getNewTokens(refreshData, 200);
    Allure.step("Проверка accessToken is not NULL", () -> {
      Assertions.assertNotNull(tokenResponse.getPayload().getAccessToken()); });
    Allure.step("Проверка refreshToken is not NULL", () -> {
      Assertions.assertNotNull(tokenResponse.getPayload().getRefreshToken()); });
  }

  /*Негативный тест получения кода 401 при обновлении пары токенов (пустой токен)*/
  @Test
  @DisplayName("Негативный тест обновления пары токенов (пустой токен)")
  @Story("Обновление пары токенов (пустой токен, код 401)")
  public void renewTokens401_emptyToken() {
    //Создание пустого refresh-токена
    AuthRefreshToken refreshToken = new AuthRefreshToken("");

    //создание данных для обновления пары токенов
    AuthLogoutRequest refreshData = usersServices.createAuthLogoutData(refreshToken);

    //Попытка обновления пары токенов, проверка получения кода 401
    AuthTokenResponse renewResponse = usersServices.getNewTokens(refreshData, 401);
    Allure.step("Проверка status=UNAUTHORIZED", () -> {
      Assertions.assertEquals("UNAUTHORIZED", renewResponse.getStatus()); });
    Allure.step("Проверка message=Invalid refresh token", () -> {
      Assertions.assertEquals("Invalid refresh token", renewResponse.getMessage()); });
  }

  /*Негативный тест получения кода 401 при обновлении пары токенов (неверный токен)*/
  @Test
  @DisplayName("Негативный тест обновления пары токенов (неверный токен)")
  @Story("Обновление пары токенов (неверный токен, код 401)")
  public void renewTokens401_wrongToken() {
    //Создание неверного refresh-токена
    AuthRefreshToken refreshToken = new AuthRefreshToken("WrongToken");

    //создание данных для обновления пары токенов
    AuthLogoutRequest refreshData = usersServices.createAuthLogoutData(refreshToken);

    //Попытка обновления пары токенов, проверка получения кода 401
    AuthTokenResponse renewResponse = usersServices.getNewTokens(refreshData, 401);
    Allure.step("Проверка status=UNAUTHORIZED", () -> {
      Assertions.assertEquals("UNAUTHORIZED", renewResponse.getStatus()); });
    Allure.step("Проверка message=Invalid refresh token", () -> {
      Assertions.assertEquals("Invalid refresh token", renewResponse.getMessage()); });
  }

  @Disabled
  /*Негативный тест получения кода 401 при обновлении пары токенов (токен отозван)*/
  @Test
  @DisplayName("Негативный тест обновления пары токенов (токен отозван)")
  @Story("Обновление пары токенов (токен отозван, код 401)")
  public void renewTokens401_logoutToken() {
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

    //вход в систему тестового пользователя, получение refreshToken
    AuthTokenResponse tokenResponse = usersServices.userLogin(authLoginData, 200);
    AuthRefreshToken refreshToken = tokenResponse.getPayload().getRefreshToken();

    //создание данных для выхода из системы
    AuthLogoutRequest logoutData = usersServices.createAuthLogoutData(refreshToken);

    //выход из системы с получением кода 200
    AuthTokenResponse logoutResponse = usersServices.userLogout(logoutData, 200);

    //Попытка обновления пары токенов отозванным токеном, проверка получения кода 401
    AuthTokenResponse renewResponse = usersServices.getNewTokens(logoutData, 401);
    Allure.step("Проверка status=UNAUTHORIZED", () -> {
      Assertions.assertEquals("UNAUTHORIZED", renewResponse.getStatus()); });
    Allure.step("Проверка message=Invalid refresh token", () -> {
      Assertions.assertEquals("Invalid refresh token", renewResponse.getMessage()); });
  }

  @Disabled
  /*Негативный тест получения кода 401 при обновлении пары токенов (токен просрочен)*/
  @Test
  @DisplayName("Негативный тест обновления пары токенов (токен просрочен)")
  @Story("Обновление пары токенов (токен просрочен, код 401)")
  public void renewTokens401_expiredToken() {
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

    //вход в систему тестового пользователя, получение refreshToken
    AuthTokenResponse tokenResponse = usersServices.userLogin(authLoginData, 200);
    AuthRefreshToken refreshToken = tokenResponse.getPayload().getRefreshToken();

    //создание данных для обновления пары токенов
    AuthLogoutRequest logoutData = usersServices.createAuthLogoutData(refreshToken);

    //просрочка refresh-токена


    //Попытка обновления пары токенов просроченным токеном, проверка получения кода 401
    AuthTokenResponse renewResponse = usersServices.getNewTokens(logoutData, 401);
    Allure.step("Проверка status=UNAUTHORIZED", () -> {
      Assertions.assertEquals("UNAUTHORIZED", renewResponse.getStatus()); });
    Allure.step("Проверка message=Invalid refresh token", () -> {
      Assertions.assertEquals("Invalid refresh token", renewResponse.getMessage()); });
  }

  @Disabled
  /*Негативный тест получения кода 401 при обновлении пары токенов (токен удаленного пользователя)*/
  @Test
  @DisplayName("Негативный тест обновления пары токенов (токен deleted user)")
  @Story("Обновление пары токенов (токен deleted user, код 401)")
  public void renewTokens401_deletedUserToken() {
    //создание данных для тестового пользователя
    String suffix = usersServices.suffix();
    UserRequestDto testUserData = usersServices.createUserTestData(suffix);

    //создание тестового пользователя
    UserRootDto testUser = usersServices.addNewUser(testUserData, 201);
    //включить пользователя в стек на удаление
    usersServices.saveUser(testUser.getPayload().getUser().getId());

    //изменение в БД статуса тестового пользователя на ACTIVE
    usersServices.changeUserStatusById(testUser.getPayload().getUser().getId(), "ACTIVE");

    //создание данных для входа в систему
    AuthLoginRequest authLoginData = usersServices.createAuthLoginData(testUser
        .getPayload().getUser().getLogin(), "javaPass" + suffix);

    //вход в систему тестового пользователя, получение refreshToken
    AuthTokenResponse tokenResponse = usersServices.userLogin(authLoginData, 200);
    AuthRefreshToken refreshToken = tokenResponse.getPayload().getRefreshToken();

    //создание данных для обновления пары токенов
    AuthLogoutRequest logoutData = usersServices.createAuthLogoutData(refreshToken);

    //удаление пользователя, владеющего refreshToken
    usersServices.deleteUserById(testUser.getPayload().getUser().getId(), 200);
    //usersServices.deleteUserByIdInDB(testUser.getPayload().getUser().getId());

    //Попытка обновления пары токенов токеном deleted user, проверка получения кода 401
    AuthTokenResponse renewResponse = usersServices.getNewTokens(logoutData, 401);
    Allure.step("Проверка status=UNAUTHORIZED", () -> {
      Assertions.assertEquals("UNAUTHORIZED", renewResponse.getStatus()); });
    Allure.step("Проверка message=Invalid refresh token", () -> {
      Assertions.assertEquals("Invalid refresh token", renewResponse.getMessage()); });

    //исключить пользователя из стека на удаление
    usersServices.getUser();
  }

  @Disabled
  /*Негативный тест получения кода 403 при обновлении пары токенов (user is INACTIVE)*/
  @Test
  @DisplayName("Негативный тест обновления пары токенов (user is INACTIVE)")
  @Story("Обновление пары токенов (user is INACTIVE, код 403)")
  public void renewTokens403_inactiveUser() {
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

    //вход в систему тестового пользователя, получение refreshToken
    AuthTokenResponse tokenResponse = usersServices.userLogin(authLoginData, 200);
    AuthRefreshToken refreshToken = tokenResponse.getPayload().getRefreshToken();

    //создание данных для обновления пары токенов
    AuthLogoutRequest logoutData = usersServices.createAuthLogoutData(refreshToken);

    //изменение в БД статуса тестового пользователя на INACTIVE
    usersServices.changeUserStatusById(testUser.getPayload().getUser().getId(), "INACTIVE");

    //Попытка обновления пары токенов с токеном user=INACTIVE, проверка получения кода 403
    AuthTokenResponse renewResponse = usersServices.getNewTokens(logoutData, 403);
    Allure.step("Проверка status=FORBIDDEN", () -> {
      Assertions.assertEquals("FORBIDDEN", renewResponse.getStatus()); });
    Allure.step("Проверка message=Forbidden: User account is not active", () -> {
      Assertions.assertEquals("Forbidden: User account is not active", renewResponse.getMessage()); });
  }

  @Disabled
  /*Негативный тест получения кода 403 при обновлении пары токенов (user is BANNED)*/
  @Test
  @DisplayName("Негативный тест обновления пары токенов (user is BANNED)")
  @Story("Обновление пары токенов (user is BANNED, код 403)")
  public void renewTokens403_bannedUser() {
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

    //вход в систему тестового пользователя, получение refreshToken
    AuthTokenResponse tokenResponse = usersServices.userLogin(authLoginData, 200);
    AuthRefreshToken refreshToken = tokenResponse.getPayload().getRefreshToken();

    //создание данных для обновления пары токенов
    AuthLogoutRequest logoutData = usersServices.createAuthLogoutData(refreshToken);

    //изменение в БД статуса тестового пользователя на BANNED
    usersServices.changeUserStatusById(testUser.getPayload().getUser().getId(), "BANNED");

    //Попытка обновления пары токенов с токеном user=BANNED, проверка получения кода 403
    AuthTokenResponse renewResponse = usersServices.getNewTokens(logoutData, 403);
    Allure.step("Проверка status=FORBIDDEN", () -> {
      Assertions.assertEquals("FORBIDDEN", renewResponse.getStatus()); });
    Allure.step("Проверка message=Forbidden: User account is banned", () -> {
      Assertions.assertEquals("Forbidden: User account is banned", renewResponse.getMessage()); });
  }

}
