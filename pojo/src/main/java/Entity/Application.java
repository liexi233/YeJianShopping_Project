package Entity;

import lombok.Data;

import java.time.LocalDateTime;

@Data
public class Application {
    private Long id;
    //用户名
    private String userAccount;
    private LocalDateTime createTime;
    private Integer status;
    private String rejectionReason;
    private String applyReason;
}
