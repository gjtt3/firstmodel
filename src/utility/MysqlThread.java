package utility;

public class MysqlThread implements Runnable{
    private String queryStr;
    private String threadName;
    private Thread queryThread;
    //private
    public MysqlThread(String threadname,String querystr){
        this.queryStr = querystr;
    }

    @Override
    public void run() {

    }

    public void start(){
        if (queryThread == null) {
            queryThread = new Thread (this, this.threadName);
            queryThread.start ();
        }
    }
}
