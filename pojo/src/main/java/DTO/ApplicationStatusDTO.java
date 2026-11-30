package DTO;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
//管理端那里提交的
public class ApplicationStatusDTO {
    //只需要两个
    private String userAccount;
    private Integer status;
    private String rejectionReason;
    private LocalDateTime createTime;
}
