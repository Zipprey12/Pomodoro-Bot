package pomodoro_app.config;

import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class DbParams {
    private String serverName;
    private String dataBaseName;
    private String dataBasePassword;
    private int dataBasePort;
    private String dataBaseUser;
}
