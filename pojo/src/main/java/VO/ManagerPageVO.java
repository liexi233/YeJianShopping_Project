package VO;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class ManagerPageVO {
    //单体的返回，因为要封装数据
    private String name;
    private Integer status;
    private LocalDateTime createTime;
    private Long createManager;
}
