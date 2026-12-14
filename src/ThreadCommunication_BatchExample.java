import java.util.*;
import java.util.concurrent.*;

class BatchSharedResource{
  private final BlockingQueue<List<Integer>> queue = new ArrayBlockingQueue<>(2);

  private static final int BATCH_SIZE = 3;

    public void publishBatch(List<Integer> batch) throws InterruptedException {
      queue.put(List.copyOf(batch));
      System.out.println("Published Batch "+ batch);
    }

    public List<Integer> consumeBatch() throws InterruptedException {
        return queue.take();
    }

  public int getBatchSize() {
        return BATCH_SIZE;
    }
}

class BatchProducer implements Runnable{
    private final BatchSharedResource resource;
    public BatchProducer(BatchSharedResource resource){
        this.resource = resource;
    }

    @Override
    public void run(){
      List<Integer> batch = new ArrayList<>();
      
      try{
        for(int i = 1; i<=10; i++){
          batch.add(i);

          System.out.println(
                    "Produced Message: " + i
                );

          if(batch.size() == resource.getBatchSize()){
            resource.publishBatch(batch);
            batch.clear();
          }
        }
        // publish remaining message
          if(!batch.isEmpty()){
            resource.publishBatch(batch);
          }

          // poision pill : signals consumer to stop
          resource.publishBatch(Collections.emptyList());
      }  catch(InterruptedException e){
          Thread.currentThread().interrupt();
      }
    }
}

class BatchConsumer implements Runnable{
    private final BatchSharedResource resource;
    public BatchConsumer(BatchSharedResource resource){
        this.resource = resource;
    }

    @Override
    public void run(){
        try{
          while(true){
          List<Integer> batch = resource.consumeBatch();
          
          if(batch.isEmpty()){
            System.out.println("BatchConsumer shutting down");
            break;
          }

           System.out.println(
                    "Received Batch: " + batch
                );

          for(Integer message: batch){
            System.out.println(
                        "Processing Message: " + message
                    );
          }

          
                // Acknowledge after successful processing
                System.out.println(
                    "Batch Acknowledged: " + batch
                );
        }
        } catch (InterruptedException e){
          Thread.currentThread().interrupt();
        }
    }
}

class ThreadCommunication_BatchExample {
    public static void main(String[] args) {
        BatchSharedResource resource = new BatchSharedResource();
        Thread producerThread = new Thread(new BatchProducer(resource));
        Thread consumerThread = new Thread(new BatchConsumer(resource));
        
        producerThread.start();
        consumerThread.start();
    }
}