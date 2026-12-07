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
 * Тесты API-метода POST api/auth/logout
 * Выход из системы
 */
@ExtendWith(UserExtensions.class)
@Epic("Тесты сервиса Аутентификация (api/auth)")
@Feature("Тесты API-метода POST /api/auth/logout")
@DisplayName("Тесты метода Выход из системы POST api/auth/logout")
public class AuthLogoutTest {
  @Inject
  private UsersServices usersServices;

  @Disabled
  /*Позитивный тест получения кода 200 при выходе из системы*/
  @Test
  @DisplayName("Позитивный тест выхода из системы")
  @Story("Выход из системы с отзывом refresh токена (код 200)")
  public void authLogout200() {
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

    //выход из системы с получением кода 200 и проверкой ответа
    AuthTokenResponse logoutResponse = usersServices.userLogout(logoutData, 200);
    Allure.step("Проверка status=OK", () -> {
      Assertions.assertEquals("OK", logoutResponse.getStatus()); });
    Allure.step("Проверка message=Logged out successfully", () -> {
      Assertions.assertEquals("Logged out successfully", logoutResponse.getMessage()); });
  }

  /*Негативный тест получения кода 401 при выходе с пустым refresh-токеном */
  @Test
  @DisplayName("Негативный тест выхода из системы")
  @Story("Выход из системы с пустым refresh-токеном (код 401)")
  public void authLogout401() {
    //Создание пустого refresh-токена
    AuthRefreshToken refreshToken = new AuthRefreshToken("");

    //создание данных для выхода из системы
    AuthLogoutRequest logoutData = usersServices.createAuthLogoutData(refreshToken);

    //выход из системы с получением кода 401
    AuthTokenResponse logoutResponse = usersServices.userLogout(logoutData, 401);
    Allure.step("Проверка status=UNAUTHORIZED", () -> {
      Assertions.assertEquals("UNAUTHORIZED", logoutResponse.getStatus()); });
    Allure.step("Проверка message=Invalid refresh token", () -> {
      Assertions.assertEquals("Invalid refresh token", logoutResponse.getMessage()); });
  }

}
