package services;

import static io.restassured.RestAssured.given;
import static org.hamcrest.Matchers.lessThan;

import com.google.inject.Inject;
import common.Specifications;
import dao.UsersDao;
import dto.*;
import io.qameta.allure.Step;
import io.restassured.module.jsv.JsonSchemaValidator;
import net.datafaker.Faker;
import org.hamcrest.Matchers;
import org.junit.jupiter.api.Assertions;
import java.util.*;
import java.util.regex.Pattern;

public class UsersServices {
  public final String baseURL = System.getProperty("baseURL");
  public final String pathURL = "/api";
  public final String userURL = "/user";
  public final String userIdURL = "/user/{id}";
  public final String userEmailURL = "/user/email/{email}";
  public final String userLoginURL = "/user/login/{login}";
  public final String userRegisterURL = "/user/register";
  private Stack<String> stack = new Stack<>();
  private static final Pattern REGEX_LOGIN =
      Pattern.compile("^[a-z0-9]{3,50}$");
  private static final Pattern REGEX_EMAIL =
      Pattern.compile("^[^\s@]+@[^\s@]+\\.[^\s@]+$");
  private final Long maxResponseTime = 10000L;
  private final UsersDao usersDao;
  private final String authLoginURL = "/auth/login";
  private final String authLogoutURL = "/auth/logout";
  private final String authRefreshURL = "/auth/refresh";
  private final String authMeURL = "/auth/me";

  //Аннотация @Inject на конструкторе говорит Guice: «чтобы построить
  // UsersServices, сначала построй UsersDao и влей его сюда».
  @Inject
  public UsersServices(UsersDao usersDao) {
    this.usersDao = usersDao;
  }

  public String getUser() {
    return stack.pop();
  }

  public void saveUser(String id) { stack.push(id); }

  public boolean stackEmpty() {
    return stack.empty();
  }

  public FioDto setFio(String first, String last, String second) {
    return FioDto.builder()
        .firstName(first)
        .lastName(last)
        .middleName(second)
        .build();
  }

  @Step("Создать нового пользователя. Код={code}. Валидация json-схемы.")
  public UserRootDto addNewUser(UserRequestDto user, Integer code) {

    return given()
          .spec(Specifications.requestSpec(baseURL, pathURL))
          .body(user)
        .when()
          .post(userRegisterURL)
        .then()
          .log().ifValidationFails()
          .time(lessThan(maxResponseTime))//Задать здесь 10сек ?
          .statusCode(code)
          .assertThat()
          .body(JsonSchemaValidator
              .matchesJsonSchemaInClasspath("getuserschema.json"))
          .extract().body().as(UserRootDto.class);
  }

  @Step("Получить пользователя по его ID={userId} Код={code}. Валидация json-схемы.")
  public UserRootDto getUserById(String userId, Integer code) {

    return given()
          .spec(Specifications.requestSpec(baseURL, pathURL))
          .pathParam("id", userId)
        .when()
          .get(userIdURL)
        .then()
          .log().ifValidationFails()
          .time(lessThan(maxResponseTime))
          .statusCode(code)
          .assertThat()
          .body(JsonSchemaValidator
              .matchesJsonSchemaInClasspath("getuserschema.json"))
          .extract().body().as(UserRootDto.class);
  }

  @Step("Получить пользователя по его Email={userEmail} Код={code}. Валидация json-схемы.")
  public UserRootDto getUserByEmail(String userEmail, Integer code) {

    return given()
          .spec(Specifications.requestSpec(baseURL, pathURL))
          .pathParam("email", userEmail)
        .when()
          .get(userEmailURL)
        .then()
          .log().ifValidationFails()
          .time(lessThan(maxResponseTime))
          .statusCode(code)
          .assertThat()
          .body(JsonSchemaValidator
              .matchesJsonSchemaInClasspath("getuserschema.json"))
          .extract().body().as(UserRootDto.class);
  }

  @Step("Получить пользователя по его Login={userLogin} Код={code}. Валидация json-схемы.")
  public UserRootDto getUserByLogin(String userLogin, Integer code) {

    return given()
          .spec(Specifications.requestSpec(baseURL, pathURL))
          .pathParam("login", userLogin)
        .when()
          .get(userLoginURL)
        .then()
          .log().ifValidationFails()
          .time(lessThan(maxResponseTime))
          .statusCode(code)
          .assertThat()
          .body(JsonSchemaValidator
              .matchesJsonSchemaInClasspath("getuserschema.json"))
          .extract().body().as(UserRootDto.class);
  }

  @Step("Получить список всех пользователей на странице={pages}. Код={code}. Валидация json-схемы.")
  public List<UserResponseDto> getAllUsers(Integer pages, Integer code) {

    return given()
          .spec(Specifications.requestSpec(baseURL, pathURL))
          .params("page", pages)
        .when()
          .get(userURL)
        .then()
          .log().ifValidationFails()
          .time(lessThan(maxResponseTime))
          //.statusCode(HttpStatus.SC_OK)
          .statusCode(code)
          .assertThat()
          .body(JsonSchemaValidator
              .matchesJsonSchemaInClasspath("getusersschema.json"))
          /*.extract().body()
          .as(new TypeRef<List<UserResponseDto>>() {});*/
          .extract().body().jsonPath().getList("payload.users", UserResponseDto.class);

  }

  @Step("Обновить данные пользователя ID={userId} Код={code}. Валидация json-схемы.")
  public UserRootDto updateUser(String userId, UserCreateDto user, Integer code) {

    return given()
          .spec(Specifications.requestSpec(baseURL, pathURL))
          .body(user)
          .pathParam("id", userId)
        .when()
          .patch(userIdURL)
        .then()
          .log().ifValidationFails()
          .time(lessThan(maxResponseTime))
          .statusCode(code)
          .assertThat()
          .body(JsonSchemaValidator
              .matchesJsonSchemaInClasspath("getuserschema.json"))
          .extract().body().as(UserRootDto.class);
  }

  @Step("Войти в систему и получить токены. Код={code}. Валидация json-схемы.")
  public AuthTokenResponse userLogin(AuthLoginRequest loginData, Integer code) {

    return given()
          .spec(Specifications.requestSpec(baseURL, pathURL))
          .body(loginData)
        .when()
          .post(authLoginURL)
        .then()
          .log().ifValidationFails()
          .time(lessThan(maxResponseTime))
          .statusCode(code)
          .body(JsonSchemaValidator
              .matchesJsonSchemaInClasspath("gettokenschema.json"))
          //.body("payload.accessToken", Matchers.notNullValue())
          //.body("payload.refreshToken", Matchers.notNullValue())
          .extract().body().as(AuthTokenResponse.class);
  }

  @Step("Выйти из системы. Код={code}.")
  public AuthTokenResponse userLogout(AuthLogoutRequest logoutData, Integer code) {

    return given()
          .spec(Specifications.requestSpec(baseURL, pathURL))
          .body(logoutData)
        .when()
          .post(authLogoutURL)
        .then()
          .log().ifValidationFails()
          .time(lessThan(maxResponseTime))
          .statusCode(code)
          //.body("message", Matchers.equalTo("Invalid refresh token"))
          //.body("status", Matchers.equalTo("UNAUTHORIZED"))
          .extract().body().as(AuthTokenResponse.class);
  }

  @Step("Обновить пару токенов по refreshToken Код={code}.")
  public AuthTokenResponse getNewTokens(AuthLogoutRequest refToken, Integer code) {
    return given()
          .spec(Specifications.requestSpec(baseURL, pathURL))
          .body(refToken)
        .when()
          .post(authRefreshURL)
        .then()
          .log().ifValidationFails()
          .time(lessThan(maxResponseTime))
          .statusCode(code)
          //.body("status", Matchers.equalTo("OK"))
          //.body("payload.accessToken", Matchers.notNullValue())
          //.body("payload.refreshToken", Matchers.notNullValue())
          .extract().body().as(AuthTokenResponse.class);
  }

  @Step("Получить текущего пользователя по accessToken. Код={code}. Валидация json-схемы.")
  public UserRootDto getMe(String accessToken, Integer code) {
    return given()
          .spec(Specifications.requestSpec(baseURL, pathURL))
          .header("Authorization", "Bearer")
          .auth().oauth2(accessToken)
        .when()
          .get(authMeURL)
        .then()
          .log().ifValidationFails()
          .time(lessThan(maxResponseTime))
          .statusCode(code)
          .assertThat()
          .body(JsonSchemaValidator
              .matchesJsonSchemaInClasspath("getuserschema.json"))
          //.body("status", Matchers.equalTo("OK"))
          //.body("payload.accessToken", Matchers.notNullValue())
          //.body("payload.refreshToken", Matchers.notNullValue())
          .extract().body().as(UserRootDto.class);
  }

  //проверка структуры данных user и регулярок полей Login и Email
  @Step("Проверить структуру данных пользователя")
  public void assertGottenUser(UserResponseDto user) {
    Assertions.assertAll(
        () -> Assertions.assertNotNull(user.getId()),
        () -> Assertions.assertNotNull(user.getLogin()),
        () -> Assertions.assertNotNull(user.getEmail()),
        () -> Assertions.assertNotNull(user.getFio()),
        () -> Assertions.assertNotNull(user.getFio().getFirstName()),
        () -> Assertions.assertNotNull(user.getFio().getLastName()),
        () -> Assertions.assertNotNull(user.getFio().getMiddleName()),
        () -> Assertions.assertFalse(user.getFio().getFirstName().isEmpty()),
        () -> Assertions.assertFalse(user.getFio().getLastName().isEmpty())
    );
    assert REGEX_LOGIN.matcher(user.getLogin()).matches() :
        "Login должен быть валидным - " + user.getLogin();
    assert REGEX_EMAIL.matcher(user.getEmail()).matches() :
        "Email должен быть валидным - " + user.getEmail();
  }

  //проверка соответствия данных полученного user и данных теста
  @Step("Проверить соответствие записанных и актуальных данных пользователя")
  public void assertGottenUserData(UserCreateDto dataset, UserResponseDto user) {
    Assertions.assertAll(
        () -> Assertions.assertEquals(dataset.getLogin().toLowerCase(), user.getLogin()),
        () -> Assertions.assertEquals(dataset.getEmail(), user.getEmail()),
        () -> Assertions.assertEquals(dataset.getFio(), user.getFio())
    );
  }

  //проверка соответствия ФИО полученного user и ФИО из тестовых данных
  @Step("Проверить соответствие записанных и актуальных ФИО пользователя")
  public void assertGottenUserFio(UserCreateDto dataset, UserResponseDto user) {
    Assertions.assertEquals(dataset.getFio(), user.getFio());
  }

  //создание suffix через Faker
  public String suffix() {
    //String suffix = UUID.randomUUID().toString().substring(0, 5);
    Random rand = new Random();
    Faker faker = new Faker();
    return faker.name().firstName() + rand.nextInt(9999);// + faker.name().title();
  }

  //создание позитивных данных для тестового пользователя через suffix
  public UserRequestDto createUserTestData(String suffix) {

    return UserRequestDto.builder()
        .user(UserCreateDto.builder()
            .login("javalogin" + suffix.toLowerCase())
            .password("javaPass" + suffix)
            .email("javaEmail" + suffix + "@gmail.com")
            //.fio(usersServices.setFio("testName", "testLastname", "testSecondname"))
            .fio(FioDto.builder() // Используем билдер напрямую, без лишнего метода-обертки
                .firstName("testName")
                .lastName("testLastname")
                .middleName("testSecondName")
                .build())
            .build())
        .build();
  }

  //создание данных для обновления тестового пользователя
  public UserCreateDto createUserUpdateData(String pass, String name, String surname, String name2) {

    return UserCreateDto.builder()
        .password(pass)
        //.fio(usersServices.setFio("name", "surname", "name2"))
        .fio(FioDto.builder() // Используем билдер напрямую, без лишнего метода-обертки
            .firstName(name)
            .lastName(surname)
            .middleName(name2)
            .build())
        .build();
  }

  //создание данных для регистрации тестового пользователя
  public UserRequestDto createUserRegisterData(String login, String pass, String email,
                                               String name, String surname, String name2) {

    return UserRequestDto.builder()
        .user(UserCreateDto.builder()
            .login(login)
            .password(pass)
            .email(email)
            //.fio(usersServices.setFio("testName", "testLastname", "testSecondname"))
            .fio(FioDto.builder() // Используем билдер напрямую, без лишнего метода-обертки
                .firstName(name)
                .lastName(surname)
                .middleName(name2)
                .build())
            .build())
        .build();
  }

  //создание данных для входа в систему
  public AuthLoginRequest createAuthLoginData(String login, String pass) {
    return AuthLoginRequest.builder()
        .login(login)
        .password(pass)
        .build();
  }

  //создание данных для выхода из системы
  public AuthLogoutRequest createAuthLogoutData(AuthRefreshToken refToken) {
    return AuthLogoutRequest.builder()
        .refreshToken(refToken)
        .build();
  }

  @Step("Удалить пользователя ID={userId} Код={code}.")
  public UserRootDto deleteUserById(String userId, Integer code) {

    return given()
          .spec(Specifications.requestSpec(baseURL, pathURL))
          .pathParam("id", userId)
        .when()
          .delete(userIdURL)
        .then()
          .log().ifValidationFails()
          .time(lessThan(maxResponseTime))
          .statusCode(code)
          .extract().body().as(UserRootDto.class);
  }

  //Проверка по login, что пользователь реально удалился из БД
  @Step("БД: Проверка удаления пользователя по login={login}")
  public boolean userRemovedFromDbByLogin(String login) {
    return !usersDao.userExistsByLogin(login);
  }

  //Проверка по ID, что пользователь реально удалился из БД
  @Step("БД: Проверка удаления пользователя по ID={id}")
  public boolean userRemovedFromDbById(String id) {
    return !usersDao.userExistsById(id);
  }

  //Проверка по ID, что пользователь реально существует в БД
  @Step("БД: Проверка создания пользователя по ID={id}")
  public boolean userExistInDbById(String id) {
    return usersDao.userExistsById(id);
  }

  @Step("БД: Изменить статус пользователя ID={id} на {status}")
  public void changeUserStatusById(String id, String status) {
    usersDao.changeUserStatus(id, status);
  }

  @Step("БД: Удалить пользователя ID={id}")
  public void deleteUserByIdInDB(String id) {
    usersDao.deleteUserById(id);
  }

  @Step("БД: Получить пользователя ID={id}")
  public UserCreateDto getExistedUserInDb(String id) {
    return usersDao.getExistedUserById(id);
  }

  //проверка соответствия данных полученного из БД user и данных теста
  @Step("БД: Проверить соответствие запрошенных и актуальных в БД данных пользователя")
  public void assertGottenUserDataDB(UserRootDto dataset, UserCreateDto userDB) {
    Assertions.assertAll(
        () -> Assertions.assertEquals(dataset.getPayload().getUser().getLogin(), userDB.getLogin()),
        () -> Assertions.assertEquals(dataset.getPayload().getUser().getEmail(), userDB.getEmail()),
        () -> Assertions.assertEquals(dataset.getPayload().getUser().getFio(), userDB.getFio())
    );
  }

  //проверка соответствия данных полученного из БД ФИО user и ФИО теста
  @Step("БД: Проверить соответствие записанных и актуальных в БД ФИО пользователя")
  public void assertGottenUserFioDB(UserCreateDto dataset, UserCreateDto userDB) {
    Assertions.assertEquals(dataset.getFio(), userDB.getFio());
  }

}
