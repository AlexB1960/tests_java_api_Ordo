package dao;

import dto.FioDto;
import dto.UserCreateDto;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.UUID;

@SuppressWarnings("resource")
public class UsersDao {
  private final String url;
  private final String user;
  private final String password;
  private volatile Connection connection;

  public UsersDao(String url, String user, String password) {
    this.url = url;
    this.user = user;
    this.password = password;
  }

  /** Паттерн ленивой инициализации (lazy init) с двойной проверкой.
   * Открывает соединение при первом обращении к БД */
  private Connection conn() {
    if (connection == null) {
      synchronized (this) {
        if (connection == null) {
          try {
            connection = DriverManager.getConnection(url, user, password);
          } catch (SQLException e) {
            throw new RuntimeException("Ошибка подключения к БД: " + url, e);
          }
        }
      }
    }
    return connection;
  }

  /** Вызывается после теста в afterEach() из UserExtensions */
  public void close() {
    try {
      if (connection != null && !connection.isClosed()) {
        connection.close();
      }
    } catch (SQLException e) {
      // соединение не закрылось — логируем, но тест не ломаем
      System.err.println("Failed to close DB connection: " + e.getMessage());
    }
  }

  /* Можно использовать: while (rs.next()), rs.getString("email")
  ps.setString(), ps.setInt(), ps.setLong(), ps.setObject(),
  ps.setObject / ps.setTimestamp для timestamp */

  /** Метод проверки существования в БД неудаленного пользователя по его логину */
  public boolean userExistsByLogin(String login) {
    try (var ps = conn().prepareStatement("SELECT 1 FROM users WHERE login = ? AND NOT is_deleted")) {
      ps.setString(1, login);
      try (var rs = ps.executeQuery()) {
        return rs.next();
      }
    } catch (SQLException e) {
      throw new RuntimeException("Ошибка БД при проверке существования логина: " + login, e);
    }
  }

  /** Метод проверки существования в БД неудаленного пользователя по его ID */
  public boolean userExistsById(String id) {
    try (var ps = conn().prepareStatement("SELECT 1 FROM users WHERE id = ? AND NOT is_deleted")) {
      ps.setObject(1, UUID.fromString(id)); //передаём настоящий UUID-тип
      try (var rs = ps.executeQuery()) {
        return rs.next();
      }
    } catch (SQLException e) {
      throw new RuntimeException("Ошибка БД при проверке существования ID: " + id, e);
    }
  }

  /** Метод удаления пользователя по его логину */
  public void deleteUserByLogin(String login) {
    try (var ps = conn().prepareStatement("DELETE FROM users WHERE login = ?")) {
      ps.setString(1, login);
      ps.executeUpdate();
    } catch (SQLException e) {
      throw new RuntimeException("Ошибка БД при удалении по login: " + login, e);
    }
  }

  /** Метод удаления пользователя по его ID */
  public void deleteUserById(String userId) {
    try (var ps = conn().prepareStatement("DELETE FROM users WHERE id = ?")) {
      ps.setObject(1, UUID.fromString(userId)); //передаём настоящий UUID-тип
      ps.executeUpdate();
    } catch (SQLException e) {
      throw new RuntimeException("Ошибка БД при удалении по ID: " + userId, e);
    }
  }

  /** Метод изменения текущего статуса пользователя по его ID */
  public void changeUserStatus(String userId, String newStatus) {
    try (var ps = conn().prepareStatement("UPDATE users SET status = ? WHERE id = ?;")) {
      ps.setString(1, newStatus);
      ps.setObject(2, UUID.fromString(userId)); //передаём настоящий UUID-тип
      ps.executeUpdate();
    } catch (SQLException e) {
      throw new RuntimeException("Ошибка БД при изменении статуса по ID: " + userId, e);
    }
  }

  /** Метод просрочки refresh-токена пользователя по его ID */


  /** Метод получения из БД данных неудаленного пользователя по его ID */
  public UserCreateDto getExistedUserById(String id) {
    UserCreateDto userDB = new UserCreateDto();
    FioDto fioDto = new FioDto();
    try (var ps = conn().prepareStatement("SELECT * FROM users WHERE id = ? AND NOT is_deleted")) {
      ps.setObject(1, UUID.fromString(id)); //передаём настоящий UUID-тип
      try (var rs = ps.executeQuery()) {
        if (rs.next()) {
          userDB.setLogin(rs.getString("login"));
          userDB.setPassword(rs.getString("password"));
          userDB.setEmail(rs.getString("email"));
          fioDto.setFirstName(rs.getString("first_name"));
          fioDto.setLastName(rs.getString("last_name"));
          fioDto.setMiddleName(rs.getString("second_name"));
          userDB.setFio(fioDto);
        }
        return userDB;
      }
    } catch (SQLException e) {
      throw new RuntimeException("Ошибка БД при получении существующего пользователя по ID: " + id, e);
    }
  }

}
