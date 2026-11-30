package DTO;

import lombok.Data;

@Data
//用户提交的
public class ApplicationDTO {
    //详情搞的,只想查询里面的理由就是了
    //搞个sql查查得了;
    //前端只提交这两个，这里只需要生成即可
    //但是申请的话好像就不是这样了，对的，因为用户好像也是这样的;
    private String userAccount;

    //完整的封装在Entity,必要时封装就是了;
    private String applyReason;

    //时间的话就在业务层那里处理即可;
    //还是要时间的

}
