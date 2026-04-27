import java.util.logging.Logger;

public class PriorityTask implements Runnable, Comparable<PriorityTask>{
    Runnable task;
    int priority;
    boolean isCompleted=false;
    long submitTime;
    long timeout;//超时时间
    Logger logger=Logger.getLogger(PriorityTask.class.getName());//日志
    public PriorityTask(Runnable task, int priority, long timeout) {
        this.task = task;
        this.priority = priority;
        this.timeout = timeout;
        this.submitTime = System.currentTimeMillis();
    }

    @Override
    public void run() {
        try{
            //超时检查
            if(System.currentTimeMillis()-submitTime>timeout){
                logger.warning("任务超时被取消，优先级："+ priority);
                return;
            }
            task.run();
            isCompleted=true;
            logger.info("任务完成，优先级："+ priority);
        } catch (Exception e) {
            logger.severe("任务异常，优先级："+ e.getMessage());
        }
    }

    @Override
    public int compareTo(PriorityTask o) {
        //优先级高的排在前面
        return Integer.compare(o.priority,this.priority);

    }
    public boolean isCompleted(){
        return isCompleted;
    }
}
