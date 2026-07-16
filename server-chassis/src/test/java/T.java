import com.xx.server.ServerApplication;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;

/**
 * @author Pakes
 * @date 2026/7/15 9:24
 */
@SpringBootTest(classes = ServerApplication.class)
public class T {

    @Test
    void test() {
       String pass = new BCryptPasswordEncoder().encode("123456");
       System.out.println(pass);
    }
}
