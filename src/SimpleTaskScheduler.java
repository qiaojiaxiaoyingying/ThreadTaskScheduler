import java.util.concurrent.BlockingDeque;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.LinkedBlockingDeque;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.logging.Logger;

public class SimpleTaskScheduler {
    PriorityThreadPoolExecutor executor;
    static Logger logger=Logger.getLogger(SimpleTaskScheduler.class.getName());
    public SimpleTaskScheduler(int corePoolSize,int maxPoolSize)
    {
        BlockingDeque<Runnable> workQueue=new LinkedBlockingDeque<>(100);
        this.executor=new PriorityThreadPoolExecutor(corePoolSize,
                maxPoolSize,
                60L, TimeUnit.SECONDS,
                workQueue );
    }
    public void submitTask(Runnable task,int priority,long timeout)
    {
        executor.submit(new PriorityTask(task,priority,timeout));
    }
    public void shutdown()
    {
        executor.shutdown();

            try {
                if(!executor.awaitTermination(60,TimeUnit.SECONDS))
                    executor.shutdownNow();
            } catch (InterruptedException e) {
                throw new RuntimeException(e);
            }

    }
    //测试
    public static void Test()
    {
        int taskCount=100;//任务数量
        AtomicInteger counter=new AtomicInteger(0);//计数器
        //单线程
        long startTime=System.currentTimeMillis();
        ExecutorService singleThreadExecutor=java.util.concurrent.Executors.newSingleThreadExecutor();//单线程执行器
        for(int i=0;i<taskCount;i++)
        {
               singleThreadExecutor.submit(()->{
                   try{
                       Thread.sleep(100);
                       counter.incrementAndGet();//计数

                   } catch (InterruptedException e) {
                       throw new RuntimeException(e);
                   }
               });
            singleThreadExecutor.shutdown();
            try {
                singleThreadExecutor.awaitTermination(1,TimeUnit.SECONDS);
            } catch (InterruptedException e) {
                throw new RuntimeException(e);
            }
            long endTime=System.currentTimeMillis();
            long timeSingle=endTime-startTime;
            System.out.println("单线程执行耗时："+timeSingle+"ms");
            //多线程执行
            counter.set(0);
            long starMulti=System.currentTimeMillis();
            SimpleTaskScheduler scheduler=new SimpleTaskScheduler(5,10);
            for(int j=0;j<taskCount;j++)
                scheduler.submitTask(()->{
                    try{
                        Thread.sleep(10);
                        counter.incrementAndGet();//计数
                    } catch (InterruptedException e) {
                        e.printStackTrace();
                    }
                },j%3,5000);//优先级循环变化，超时5s
            scheduler.shutdown();//停止
            long timeMulti=System.currentTimeMillis()-starMulti;
            System.out.println("多线程(5核心)执行100个任务耗时："+timeMulti+"ms");
            System.out.println("性能提升："+String.format("%.2f",(double)timeSingle/timeMulti)+"倍");
        }

    }
    public static void main(String[] args) {
        logger.info("=======简易多线程任务调度器启动========");
        Test();
    }
}
