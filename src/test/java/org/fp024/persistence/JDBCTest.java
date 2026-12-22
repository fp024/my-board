package org.fp024.persistence;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;

import java.io.IOException;
import java.io.InputStream;
import java.sql.Connection;
import java.sql.DriverManager;
import java.util.Properties;
import lombok.extern.slf4j.Slf4j;
import org.junit.jupiter.api.Test;
import org.springframework.util.PropertyPlaceholderHelper;

@Slf4j
class JDBCTest {
  private static final Properties DATABASE_PROPERTIES = getDBProperties();

  public static Properties getDBProperties() {
    Properties properties = new Properties();
    try (InputStream reader =
        JDBCTest.class.getClassLoader().getResourceAsStream("database.properties")) {
      properties.load(reader);
    } catch (IOException e) {
      throw new IllegalStateException(e);
    }
    return properties;
  }

  static {
    try {
      Class.forName(DATABASE_PROPERTIES.get("jdbc.driver").toString());
    } catch (Exception e) {
      log.error(e.getMessage(), e);
    }
  }

  // 클래스 상단에 한 번만 선언해 두고 재사용
  private static final PropertyPlaceholderHelper PLACEHOLDER_HELPER =
      new PropertyPlaceholderHelper("${", "}", ":", '\\', true);

  @Test
  void testConnection() {
    // 사용할 때 (시스템 환경 변수 기준으로 치환, 없으면 : 뒤의 기본값 반환)
    String rawUrl = DATABASE_PROPERTIES.getProperty("jdbc.url");
    String rawUser = DATABASE_PROPERTIES.getProperty("jdbc.username");
    String rawPassword = DATABASE_PROPERTIES.getProperty("jdbc.password");

    String url = PLACEHOLDER_HELPER.replacePlaceholders(rawUrl, System::getenv);
    String user = PLACEHOLDER_HELPER.replacePlaceholders(rawUser, System::getenv);
    String password = PLACEHOLDER_HELPER.replacePlaceholders(rawPassword, System::getenv);

    assertDoesNotThrow(() -> {
      try (Connection con = DriverManager.getConnection(url, user, password)) {
        log.info("{}", con);
      }
    });
  }
}
