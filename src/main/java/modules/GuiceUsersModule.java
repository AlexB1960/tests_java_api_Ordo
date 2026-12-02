package modules;

import com.google.inject.AbstractModule;
import com.google.inject.Provides;
import com.google.inject.Singleton;
import dao.UsersDao;
import services.UsersServices;

public class GuiceUsersModule extends AbstractModule {

  @Provides
  @Singleton
  public UsersDao getUsersDao() {
    return new UsersDao(
        System.getProperty("db.url"),
        System.getProperty("db.user"),
        System.getProperty("db.password"));
  }

  @Provides
  @Singleton
  public UsersServices getUsersServices(UsersDao dao) {
    return new UsersServices(dao);
  }

}
