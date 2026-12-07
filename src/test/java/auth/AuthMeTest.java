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
 * Тесты API-метода GET /api/auth/me
 * Текущий пользователь
 */
@ExtendWith(UserExtensions.class)
@Epic("Тесты сервиса Аутентификация (api/auth)")
@Feature("Тесты API-метода GET /api/auth/me")
@DisplayName("Тесты метода Текущий пользователь GET api/auth/me")
public class AuthMeTest {
  @Inject
  private UsersServices usersServices;

  @Disabled
  /*Позитивный тест получения кода 200 при получении текущего пользователя*/
  @Test
  @DisplayName("Позитивный тест получения текущего пользователя по accessToken")
  @Story("Получение текущего пользователя по accessToken (код 200)")
  public void getMe200() {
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

    //вход в систему тестового пользователя, получение токенов
    AuthTokenResponse tokenResponse = usersServices.userLogin(authLoginData, 200);

    //получение текущего пользователя по accessToken
    UserRootDto meUser = usersServices.getMe(tokenResponse.getPayload()
        .getAccessToken().getValue(), 200);

    //проверка-сравнение данных созданного и полученного пользователей
    usersServices.assertGottenUser(meUser.getPayload().getUser());
    usersServices.assertGottenUserData(testUserData.getUser(), meUser.getPayload().getUser());

    //запрос получения из БД тестового пользователя по id
    UserCreateDto dbUser = usersServices.getExistedUserInDb(testUser.getPayload().getUser().getId());

    //проверка-сравнение полученного через токен и полученного через БД пользователей
    usersServices.assertGottenUserDataDB(meUser, dbUser);
  }

  /*Негативный тест получения текущего пользователя без accessToken*/
  @Test
  @DisplayName("Негативный тест получения текущего пользователя без accessToken")
  @Story("Получение текущего пользователя без accessToken (код 401)")
  public void getMe401_emptyAccessToken() {
    //получение текущего пользователя по accessToken
    UserRootDto meUser = usersServices.getMe("", 401);

    //Проверка полученного ответа
    Allure.step("Проверка status=UNAUTHORIZED", () -> {
      Assertions.assertEquals("UNAUTHORIZED", meUser.getStatus()); });
    Allure.step("Проверка message=Authentication required", () -> {
      Assertions.assertEquals("Authentication required", meUser.getMessage()); });
  }

  /*Негативный тест получения текущего пользователя по неверному accessToken*/
  @Test
  @DisplayName("Негативный тест получения текущего пользователя по неверному accessToken")
  @Story("Получение текущего пользователя по неверному accessToken (код 401)")
  public void getMe401_wrongAccessToken() {
    //получение текущего пользователя по accessToken
    UserRootDto meUser = usersServices.getMe("WrongAccessToken", 401);

    //Проверка полученного ответа
    Allure.step("Проверка status=UNAUTHORIZED", () -> {
      Assertions.assertEquals("UNAUTHORIZED", meUser.getStatus()); });
    Allure.step("Проверка message=Authentication required", () -> {
      Assertions.assertEquals("Authentication required", meUser.getMessage()); });
  }

  /*Негативный тест получения текущего пользователя по отозванному accessToken*/
  @Test
  @DisplayName("Негативный тест получения текущего пользователя по отозванному accessToken")
  @Story("Получение текущего пользователя по отозванному accessToken (код 401)")
  public void getMe401_logoutAccessToken() {
    //получение текущего пользователя по отозванному accessToken
    UserRootDto meUser = usersServices.getMe("eyJhbGciOiJSUzI1NiJ9.eyJzdWIiOiIwODIwNzFjMi1kOTk3LTQyNWItYjE3Yi1kYzg2OTdlMDk1YTQiLCJqdGkiOiJhMDA3NWVhNC00Y2UzLTRiZDgtYWI0MC04NTVmNzU5ZmU4ZjAiLCJpYXQ"
        + "iOjE3OTU3MDA5NzUsImV4cCI6MTc5NTcwMTg3NX0.iMOmdlSoO2aMBGINk9Bbeyb0U1CCQhUfodnbquVO7cmJhx5owRijykHsrMk6psGHFVOTSTTvTDfDXjIGhlKD6Czid6uUI7UWigFW7XUVcoir1ax5r9phNihcUgpcr0uKI6vBqSk7t3d-dBDX"
        + "uSHMMW6jvwhTiVW5jglzFyy0XFDTiGtEyd6MBFWLU_mHV0vbacVYcumVjPKU77n2ney_kjE1xAU32gtgaFP1F7SLbVF2Q_1BzE7fXmnJRBBXqpDVof4GmwHYOmalOhS1CEfJf_bFoxXLqFWaSj6MflK34pFDEmajanGg_gVQlQl8tLc5-JU_JsDiO"
        + "FHyed9vPqSMhA", 401);

    //Проверка полученного ответа
    Allure.step("Проверка status=UNAUTHORIZED", () -> {
      Assertions.assertEquals("UNAUTHORIZED", meUser.getStatus()); });
    Allure.step("Проверка message=Authentication required", () -> {
      Assertions.assertEquals("Authentication required", meUser.getMessage()); });
  }

  @Disabled
  /*Негативный тест получения текущего пользователя и кода 401 (токен просрочен)*/
  @Test
  @DisplayName("Негативный тест получения текущего пользователя (токен просрочен)")
  @Story("Получение текущего пользователя (токен просрочен, код 401)")
  public void getMe401_expiredToken() {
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

    //вход в систему тестового пользователя, получение accessToken
    AuthTokenResponse tokenResponse = usersServices.userLogin(authLoginData, 200);
    AuthAccessToken accessToken = tokenResponse.getPayload().getAccessToken();

    //просрочка access-токена


    //получение текущего пользователя по просроченному accessToken
    UserRootDto meUser = usersServices.getMe(accessToken.getValue(), 401);

    //Проверка полученного ответа
    Allure.step("Проверка status=UNAUTHORIZED", () -> {
      Assertions.assertEquals("UNAUTHORIZED", meUser.getStatus()); });
    Allure.step("Проверка message=Authentication required", () -> {
      Assertions.assertEquals("Authentication required", meUser.getMessage()); });
  }

  @Disabled
  /*Негативный тест получения текущего пользователя, код 403 (user is INACTIVE)*/
  @Test
  @DisplayName("Негативный тест получения текущего пользователя (user is INACTIVE)")
  @Story("Получение текущего пользователя (user is INACTIVE, код 403)")
  public void getMe403_inactiveUser() {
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

    //вход в систему тестового пользователя, получение accessToken
    AuthTokenResponse tokenResponse = usersServices.userLogin(authLoginData, 200);
    AuthAccessToken accessToken = tokenResponse.getPayload().getAccessToken();

    //изменение в БД статуса тестового пользователя на INACTIVE
    usersServices.changeUserStatusById(testUser.getPayload().getUser().getId(), "INACTIVE");

    //получение текущего пользователя со статусом INACTIVE
    UserRootDto meUser = usersServices.getMe(accessToken.getValue(), 403);

    //Проверка полученного ответа
    Allure.step("Проверка status=FORBIDDEN", () -> {
      Assertions.assertEquals("FORBIDDEN", meUser.getStatus()); });
    Allure.step("Проверка message=Forbidden: User account is not active", () -> {
      Assertions.assertEquals("Forbidden: User account is not active", meUser.getMessage()); });
  }

  @Disabled
  /*Негативный тест получения текущего пользователя, код 403 (user is BANNED)*/
  @Test
  @DisplayName("Негативный тест получения текущего пользователя (user is BANNED)")
  @Story("Получение текущего пользователя (user is BANNED, код 403)")
  public void getMe403_bannedUser() {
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

    //вход в систему тестового пользователя, получение accessToken
    AuthTokenResponse tokenResponse = usersServices.userLogin(authLoginData, 200);
    AuthAccessToken accessToken = tokenResponse.getPayload().getAccessToken();

    //изменение в БД статуса тестового пользователя на BANNED
    usersServices.changeUserStatusById(testUser.getPayload().getUser().getId(), "BANNED");

    //получение текущего пользователя со статусом BANNED
    UserRootDto meUser = usersServices.getMe(accessToken.getValue(), 403);

    //Проверка полученного ответа
    Allure.step("Проверка status=FORBIDDEN", () -> {
      Assertions.assertEquals("FORBIDDEN", meUser.getStatus()); });
    Allure.step("Проверка message=Forbidden: User account is banned", () -> {
      Assertions.assertEquals("Forbidden: User account is banned", meUser.getMessage()); });
  }

}
