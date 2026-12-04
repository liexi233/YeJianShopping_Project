package context;
//ThreadLocal
//盒子里面存的就是你想填的值就是了
public class BaseContext {

    //注意存的是用户ID
    public static ThreadLocal<Long> threadLocal=new ThreadLocal<>();

    //设置盒子;
    public static void setCurrentId(Long id){
        threadLocal.set(id);
    }

    //其他的也是;
    public static Long getCurrentId(){
        return threadLocal.get();
    }
    public static void removeCurrentId(){
        threadLocal.remove();
        //移除这个线程用户的id,线程复用用的是线程池技术;
    }

}
