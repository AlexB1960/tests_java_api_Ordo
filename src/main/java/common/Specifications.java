package common;

import io.qameta.allure.restassured.AllureRestAssured;
import io.restassured.builder.RequestSpecBuilder;
import io.restassured.builder.ResponseSpecBuilder;
import io.restassured.filter.Filter;
import io.restassured.http.ContentType;
import io.restassured.specification.RequestSpecification;
import io.restassured.specification.ResponseSpecification;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/** Спека с фильтром кешируется в Specifications, сервисы явно передают
 * её в given(), а UserExtensions занимается только Guice-инжекцией
 * и очисткой — без каких-либо глобальных вызовов Rest Assured. */
public class Specifications {

  /** Кеш спек: immutable после создания, безопасен для параллельного чтения.
   * ConcurrentHashMap — потокобезопасен: при параллельных тестах двa потока
   * не соберут две разные спеки, один из них подождёт и получит результат первого.*/
  private static final Map<String, RequestSpecification> SPEC_CACHE = new ConcurrentHashMap<>();

  /** Один экземпляр Allure-фильтра на всю JVM. */
  private static final Filter ALLURE_FILTER = new AllureRestAssured();

  /** Кешированная спека — это разделяемая только для чтения конфигурация.
   * RequestSpecification, созданная RequestSpecBuilder и записанная в ConcurrentHashMap,
   * после создания никем не модифицируется — потоки её только читают. */
  public static RequestSpecification requestSpec(String url, String path) {
    return SPEC_CACHE.computeIfAbsent(url + "|" + path, key ->
        new RequestSpecBuilder()
            .setBaseUri(url)
            .setBasePath(path)
            .setContentType(ContentType.JSON)
            .addFilter(ALLURE_FILTER)  // фильтр живёт в спеке
            .build());
  }

  /** Оставил для совместимости; можно удалить, если ответ проверяется через .statusCode(...). */
  public static ResponseSpecification responseSpec(int expectedCode) {
    return new ResponseSpecBuilder()
        .expectStatusCode(expectedCode)
        .build();
  }

  /** Запрещает писать new Specifications() из других классов и изнутри самого класса */
  private Specifications() {
    throw new IllegalStateException("Utility class");
  }

}
