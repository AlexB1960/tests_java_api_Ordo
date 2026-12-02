package extensions;

import com.google.inject.Guice;
import com.google.inject.Injector;
import dao.UsersDao;
import modules.GuiceUsersModule;
import org.junit.jupiter.api.extension.*;
import services.UsersServices;

/** Инжектор кладётся в store метода, не нулится (remove возвращает null,
 * если уже забран), и всё, что нужно в afterEach, читается из того же
 * контекста. У каждого теста теперь свой экземпляр UsersServices со своим
 * стеком созданных пользователей — очистка в afterEach гарантированно
 * трогает только «своих» пользователей. */
public class UserExtensions implements BeforeEachCallback, AfterEachCallback {

  /* ExtensionContext — это карточка текущего теста, которую JUnit сам
  передаёт в твои методы. В ней лежит: какой это тест (имя метода, класс),
  сам тестовый объект(getRequiredTestInstance()), и «карман» для данных NS */
  private static final ExtensionContext.Namespace NS =
      ExtensionContext.Namespace.create(UserExtensions.class);
  private static final String KEY = "injector";

  @Override
  public void beforeEach(ExtensionContext context) {
    /* Сборка фабрики по рецепту. Глагол «create» здесь ключевой: до
    этой строки инжектора не существовало — после неё есть работающая
    фабрика, внутри которой создан (лениво) единственный UsersServices.
    Инжектор — локальная переменная метода, то есть свой инжектор на
    каждый тест — именно это даёт изоляцию параллельных тестов.*/
    Injector injector = Guice.createInjector(new GuiceUsersModule());
    /* context.getRequiredTestInstance() — берём из контекста сам тестовый
    объект, тот самый экземпляр класса UsersListGetTest (или другого),
    в котором сейчас выполняется тест;
    injector.injectMembers(...) — Guice проходит по полям этого объекта
    и заполняет те, что помечены @Inject*/
    injector.injectMembers(context.getRequiredTestInstance());
    /* свой injector на каждый тест — изолирован по построению.
    getStore(NS) — это персональный ящик текущего теста.
    put(KEY, injector) кладёт туда инжектор под меткой "injector"*/
    context.getStore(NS).put(KEY, injector);
  }

  @Override
  public void afterEach(ExtensionContext context) {
    /* Забрать инжектор из кармана и сразу его оттуда вынуть. Два
    действия одним методом: прочитать значение по ключу и удалить запись.
    Injector.class — подсказка о типе: хранилище хранит Object,
    и мы просим достать и привести к Injector */
    Injector injector = context.getStore(NS).remove(KEY, Injector.class);
    if (injector == null) {
      return;
    }
    try {
      /* Запрос объекта у фабрики. Это зеркальное действие к @Inject - здесь
      мы руками просим фабрику выдать UsersServices. Guice смотрит в рецепт
      модуля → находит @Provides-метод → возвращает синглтон этого инжектора
      (того самого, «карманного», что мы достали из store). */
      // Allure.step("Очистка тестовых пользователей", () -> { ... });
      UsersServices usersServices = injector.getInstance(UsersServices.class);
      /* цикл while вычищает стек пользователей, созданных этим тестом, —
      причём именно этого теста, потому что UsersServices у него собственный. */
      while (!usersServices.stackEmpty()) {
        try {
          usersServices.deleteUserById(usersServices.getUser(), 200);
        } catch (RuntimeException e) {
          System.err.println("Очистка: не удалось удалить пользователя — " + e.getMessage());
          continue;
        }
      }
    } finally {
      // Закрытие соединения с БД
      injector.getInstance(UsersDao.class).close();
    }
  }

}
