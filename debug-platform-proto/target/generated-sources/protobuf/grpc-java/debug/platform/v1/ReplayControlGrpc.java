package debug.platform.v1;

import static io.grpc.MethodDescriptor.generateFullMethodName;

/**
 */
@javax.annotation.Generated(
    value = "by gRPC proto compiler (version 1.65.0)",
    comments = "Source: debug/platform/v1/debug_platform_v1.proto")
@io.grpc.stub.annotations.GrpcGenerated
public final class ReplayControlGrpc {

  private ReplayControlGrpc() {}

  public static final java.lang.String SERVICE_NAME = "debug.platform.v1.ReplayControl";

  // Static method descriptors that strictly reflect the proto.
  private static volatile io.grpc.MethodDescriptor<debug.platform.v1.StartReplayRequest,
      debug.platform.v1.StartReplayResponse> getStartReplayMethod;

  @io.grpc.stub.annotations.RpcMethod(
      fullMethodName = SERVICE_NAME + '/' + "StartReplay",
      requestType = debug.platform.v1.StartReplayRequest.class,
      responseType = debug.platform.v1.StartReplayResponse.class,
      methodType = io.grpc.MethodDescriptor.MethodType.UNARY)
  public static io.grpc.MethodDescriptor<debug.platform.v1.StartReplayRequest,
      debug.platform.v1.StartReplayResponse> getStartReplayMethod() {
    io.grpc.MethodDescriptor<debug.platform.v1.StartReplayRequest, debug.platform.v1.StartReplayResponse> getStartReplayMethod;
    if ((getStartReplayMethod = ReplayControlGrpc.getStartReplayMethod) == null) {
      synchronized (ReplayControlGrpc.class) {
        if ((getStartReplayMethod = ReplayControlGrpc.getStartReplayMethod) == null) {
          ReplayControlGrpc.getStartReplayMethod = getStartReplayMethod =
              io.grpc.MethodDescriptor.<debug.platform.v1.StartReplayRequest, debug.platform.v1.StartReplayResponse>newBuilder()
              .setType(io.grpc.MethodDescriptor.MethodType.UNARY)
              .setFullMethodName(generateFullMethodName(SERVICE_NAME, "StartReplay"))
              .setSampledToLocalTracing(true)
              .setRequestMarshaller(io.grpc.protobuf.ProtoUtils.marshaller(
                  debug.platform.v1.StartReplayRequest.getDefaultInstance()))
              .setResponseMarshaller(io.grpc.protobuf.ProtoUtils.marshaller(
                  debug.platform.v1.StartReplayResponse.getDefaultInstance()))
              .setSchemaDescriptor(new ReplayControlMethodDescriptorSupplier("StartReplay"))
              .build();
        }
      }
    }
    return getStartReplayMethod;
  }

  private static volatile io.grpc.MethodDescriptor<debug.platform.v1.RestoreRequest,
      debug.platform.v1.RestoreResponse> getRestoreToEventMethod;

  @io.grpc.stub.annotations.RpcMethod(
      fullMethodName = SERVICE_NAME + '/' + "RestoreToEvent",
      requestType = debug.platform.v1.RestoreRequest.class,
      responseType = debug.platform.v1.RestoreResponse.class,
      methodType = io.grpc.MethodDescriptor.MethodType.UNARY)
  public static io.grpc.MethodDescriptor<debug.platform.v1.RestoreRequest,
      debug.platform.v1.RestoreResponse> getRestoreToEventMethod() {
    io.grpc.MethodDescriptor<debug.platform.v1.RestoreRequest, debug.platform.v1.RestoreResponse> getRestoreToEventMethod;
    if ((getRestoreToEventMethod = ReplayControlGrpc.getRestoreToEventMethod) == null) {
      synchronized (ReplayControlGrpc.class) {
        if ((getRestoreToEventMethod = ReplayControlGrpc.getRestoreToEventMethod) == null) {
          ReplayControlGrpc.getRestoreToEventMethod = getRestoreToEventMethod =
              io.grpc.MethodDescriptor.<debug.platform.v1.RestoreRequest, debug.platform.v1.RestoreResponse>newBuilder()
              .setType(io.grpc.MethodDescriptor.MethodType.UNARY)
              .setFullMethodName(generateFullMethodName(SERVICE_NAME, "RestoreToEvent"))
              .setSampledToLocalTracing(true)
              .setRequestMarshaller(io.grpc.protobuf.ProtoUtils.marshaller(
                  debug.platform.v1.RestoreRequest.getDefaultInstance()))
              .setResponseMarshaller(io.grpc.protobuf.ProtoUtils.marshaller(
                  debug.platform.v1.RestoreResponse.getDefaultInstance()))
              .setSchemaDescriptor(new ReplayControlMethodDescriptorSupplier("RestoreToEvent"))
              .build();
        }
      }
    }
    return getRestoreToEventMethod;
  }

  private static volatile io.grpc.MethodDescriptor<debug.platform.v1.StepRequest,
      debug.platform.v1.StepResponse> getStepMethod;

  @io.grpc.stub.annotations.RpcMethod(
      fullMethodName = SERVICE_NAME + '/' + "Step",
      requestType = debug.platform.v1.StepRequest.class,
      responseType = debug.platform.v1.StepResponse.class,
      methodType = io.grpc.MethodDescriptor.MethodType.UNARY)
  public static io.grpc.MethodDescriptor<debug.platform.v1.StepRequest,
      debug.platform.v1.StepResponse> getStepMethod() {
    io.grpc.MethodDescriptor<debug.platform.v1.StepRequest, debug.platform.v1.StepResponse> getStepMethod;
    if ((getStepMethod = ReplayControlGrpc.getStepMethod) == null) {
      synchronized (ReplayControlGrpc.class) {
        if ((getStepMethod = ReplayControlGrpc.getStepMethod) == null) {
          ReplayControlGrpc.getStepMethod = getStepMethod =
              io.grpc.MethodDescriptor.<debug.platform.v1.StepRequest, debug.platform.v1.StepResponse>newBuilder()
              .setType(io.grpc.MethodDescriptor.MethodType.UNARY)
              .setFullMethodName(generateFullMethodName(SERVICE_NAME, "Step"))
              .setSampledToLocalTracing(true)
              .setRequestMarshaller(io.grpc.protobuf.ProtoUtils.marshaller(
                  debug.platform.v1.StepRequest.getDefaultInstance()))
              .setResponseMarshaller(io.grpc.protobuf.ProtoUtils.marshaller(
                  debug.platform.v1.StepResponse.getDefaultInstance()))
              .setSchemaDescriptor(new ReplayControlMethodDescriptorSupplier("Step"))
              .build();
        }
      }
    }
    return getStepMethod;
  }

  private static volatile io.grpc.MethodDescriptor<debug.platform.v1.ContinueRequest,
      debug.platform.v1.ContinueResponse> getContinueMethod;

  @io.grpc.stub.annotations.RpcMethod(
      fullMethodName = SERVICE_NAME + '/' + "Continue",
      requestType = debug.platform.v1.ContinueRequest.class,
      responseType = debug.platform.v1.ContinueResponse.class,
      methodType = io.grpc.MethodDescriptor.MethodType.UNARY)
  public static io.grpc.MethodDescriptor<debug.platform.v1.ContinueRequest,
      debug.platform.v1.ContinueResponse> getContinueMethod() {
    io.grpc.MethodDescriptor<debug.platform.v1.ContinueRequest, debug.platform.v1.ContinueResponse> getContinueMethod;
    if ((getContinueMethod = ReplayControlGrpc.getContinueMethod) == null) {
      synchronized (ReplayControlGrpc.class) {
        if ((getContinueMethod = ReplayControlGrpc.getContinueMethod) == null) {
          ReplayControlGrpc.getContinueMethod = getContinueMethod =
              io.grpc.MethodDescriptor.<debug.platform.v1.ContinueRequest, debug.platform.v1.ContinueResponse>newBuilder()
              .setType(io.grpc.MethodDescriptor.MethodType.UNARY)
              .setFullMethodName(generateFullMethodName(SERVICE_NAME, "Continue"))
              .setSampledToLocalTracing(true)
              .setRequestMarshaller(io.grpc.protobuf.ProtoUtils.marshaller(
                  debug.platform.v1.ContinueRequest.getDefaultInstance()))
              .setResponseMarshaller(io.grpc.protobuf.ProtoUtils.marshaller(
                  debug.platform.v1.ContinueResponse.getDefaultInstance()))
              .setSchemaDescriptor(new ReplayControlMethodDescriptorSupplier("Continue"))
              .build();
        }
      }
    }
    return getContinueMethod;
  }

  private static volatile io.grpc.MethodDescriptor<debug.platform.v1.ListEventsRequest,
      debug.platform.v1.ListEventsResponse> getListEventsMethod;

  @io.grpc.stub.annotations.RpcMethod(
      fullMethodName = SERVICE_NAME + '/' + "ListEvents",
      requestType = debug.platform.v1.ListEventsRequest.class,
      responseType = debug.platform.v1.ListEventsResponse.class,
      methodType = io.grpc.MethodDescriptor.MethodType.UNARY)
  public static io.grpc.MethodDescriptor<debug.platform.v1.ListEventsRequest,
      debug.platform.v1.ListEventsResponse> getListEventsMethod() {
    io.grpc.MethodDescriptor<debug.platform.v1.ListEventsRequest, debug.platform.v1.ListEventsResponse> getListEventsMethod;
    if ((getListEventsMethod = ReplayControlGrpc.getListEventsMethod) == null) {
      synchronized (ReplayControlGrpc.class) {
        if ((getListEventsMethod = ReplayControlGrpc.getListEventsMethod) == null) {
          ReplayControlGrpc.getListEventsMethod = getListEventsMethod =
              io.grpc.MethodDescriptor.<debug.platform.v1.ListEventsRequest, debug.platform.v1.ListEventsResponse>newBuilder()
              .setType(io.grpc.MethodDescriptor.MethodType.UNARY)
              .setFullMethodName(generateFullMethodName(SERVICE_NAME, "ListEvents"))
              .setSampledToLocalTracing(true)
              .setRequestMarshaller(io.grpc.protobuf.ProtoUtils.marshaller(
                  debug.platform.v1.ListEventsRequest.getDefaultInstance()))
              .setResponseMarshaller(io.grpc.protobuf.ProtoUtils.marshaller(
                  debug.platform.v1.ListEventsResponse.getDefaultInstance()))
              .setSchemaDescriptor(new ReplayControlMethodDescriptorSupplier("ListEvents"))
              .build();
        }
      }
    }
    return getListEventsMethod;
  }

  /**
   * Creates a new async stub that supports all call types for the service
   */
  public static ReplayControlStub newStub(io.grpc.Channel channel) {
    io.grpc.stub.AbstractStub.StubFactory<ReplayControlStub> factory =
      new io.grpc.stub.AbstractStub.StubFactory<ReplayControlStub>() {
        @java.lang.Override
        public ReplayControlStub newStub(io.grpc.Channel channel, io.grpc.CallOptions callOptions) {
          return new ReplayControlStub(channel, callOptions);
        }
      };
    return ReplayControlStub.newStub(factory, channel);
  }

  /**
   * Creates a new blocking-style stub that supports unary and streaming output calls on the service
   */
  public static ReplayControlBlockingStub newBlockingStub(
      io.grpc.Channel channel) {
    io.grpc.stub.AbstractStub.StubFactory<ReplayControlBlockingStub> factory =
      new io.grpc.stub.AbstractStub.StubFactory<ReplayControlBlockingStub>() {
        @java.lang.Override
        public ReplayControlBlockingStub newStub(io.grpc.Channel channel, io.grpc.CallOptions callOptions) {
          return new ReplayControlBlockingStub(channel, callOptions);
        }
      };
    return ReplayControlBlockingStub.newStub(factory, channel);
  }

  /**
   * Creates a new ListenableFuture-style stub that supports unary calls on the service
   */
  public static ReplayControlFutureStub newFutureStub(
      io.grpc.Channel channel) {
    io.grpc.stub.AbstractStub.StubFactory<ReplayControlFutureStub> factory =
      new io.grpc.stub.AbstractStub.StubFactory<ReplayControlFutureStub>() {
        @java.lang.Override
        public ReplayControlFutureStub newStub(io.grpc.Channel channel, io.grpc.CallOptions callOptions) {
          return new ReplayControlFutureStub(channel, callOptions);
        }
      };
    return ReplayControlFutureStub.newStub(factory, channel);
  }

  /**
   */
  public interface AsyncService {

    /**
     */
    default void startReplay(debug.platform.v1.StartReplayRequest request,
        io.grpc.stub.StreamObserver<debug.platform.v1.StartReplayResponse> responseObserver) {
      io.grpc.stub.ServerCalls.asyncUnimplementedUnaryCall(getStartReplayMethod(), responseObserver);
    }

    /**
     */
    default void restoreToEvent(debug.platform.v1.RestoreRequest request,
        io.grpc.stub.StreamObserver<debug.platform.v1.RestoreResponse> responseObserver) {
      io.grpc.stub.ServerCalls.asyncUnimplementedUnaryCall(getRestoreToEventMethod(), responseObserver);
    }

    /**
     */
    default void step(debug.platform.v1.StepRequest request,
        io.grpc.stub.StreamObserver<debug.platform.v1.StepResponse> responseObserver) {
      io.grpc.stub.ServerCalls.asyncUnimplementedUnaryCall(getStepMethod(), responseObserver);
    }

    /**
     */
    default void continue_(debug.platform.v1.ContinueRequest request,
        io.grpc.stub.StreamObserver<debug.platform.v1.ContinueResponse> responseObserver) {
      io.grpc.stub.ServerCalls.asyncUnimplementedUnaryCall(getContinueMethod(), responseObserver);
    }

    /**
     */
    default void listEvents(debug.platform.v1.ListEventsRequest request,
        io.grpc.stub.StreamObserver<debug.platform.v1.ListEventsResponse> responseObserver) {
      io.grpc.stub.ServerCalls.asyncUnimplementedUnaryCall(getListEventsMethod(), responseObserver);
    }
  }

  /**
   * Base class for the server implementation of the service ReplayControl.
   */
  public static abstract class ReplayControlImplBase
      implements io.grpc.BindableService, AsyncService {

    @java.lang.Override public final io.grpc.ServerServiceDefinition bindService() {
      return ReplayControlGrpc.bindService(this);
    }
  }

  /**
   * A stub to allow clients to do asynchronous rpc calls to service ReplayControl.
   */
  public static final class ReplayControlStub
      extends io.grpc.stub.AbstractAsyncStub<ReplayControlStub> {
    private ReplayControlStub(
        io.grpc.Channel channel, io.grpc.CallOptions callOptions) {
      super(channel, callOptions);
    }

    @java.lang.Override
    protected ReplayControlStub build(
        io.grpc.Channel channel, io.grpc.CallOptions callOptions) {
      return new ReplayControlStub(channel, callOptions);
    }

    /**
     */
    public void startReplay(debug.platform.v1.StartReplayRequest request,
        io.grpc.stub.StreamObserver<debug.platform.v1.StartReplayResponse> responseObserver) {
      io.grpc.stub.ClientCalls.asyncUnaryCall(
          getChannel().newCall(getStartReplayMethod(), getCallOptions()), request, responseObserver);
    }

    /**
     */
    public void restoreToEvent(debug.platform.v1.RestoreRequest request,
        io.grpc.stub.StreamObserver<debug.platform.v1.RestoreResponse> responseObserver) {
      io.grpc.stub.ClientCalls.asyncUnaryCall(
          getChannel().newCall(getRestoreToEventMethod(), getCallOptions()), request, responseObserver);
    }

    /**
     */
    public void step(debug.platform.v1.StepRequest request,
        io.grpc.stub.StreamObserver<debug.platform.v1.StepResponse> responseObserver) {
      io.grpc.stub.ClientCalls.asyncUnaryCall(
          getChannel().newCall(getStepMethod(), getCallOptions()), request, responseObserver);
    }

    /**
     */
    public void continue_(debug.platform.v1.ContinueRequest request,
        io.grpc.stub.StreamObserver<debug.platform.v1.ContinueResponse> responseObserver) {
      io.grpc.stub.ClientCalls.asyncUnaryCall(
          getChannel().newCall(getContinueMethod(), getCallOptions()), request, responseObserver);
    }

    /**
     */
    public void listEvents(debug.platform.v1.ListEventsRequest request,
        io.grpc.stub.StreamObserver<debug.platform.v1.ListEventsResponse> responseObserver) {
      io.grpc.stub.ClientCalls.asyncUnaryCall(
          getChannel().newCall(getListEventsMethod(), getCallOptions()), request, responseObserver);
    }
  }

  /**
   * A stub to allow clients to do synchronous rpc calls to service ReplayControl.
   */
  public static final class ReplayControlBlockingStub
      extends io.grpc.stub.AbstractBlockingStub<ReplayControlBlockingStub> {
    private ReplayControlBlockingStub(
        io.grpc.Channel channel, io.grpc.CallOptions callOptions) {
      super(channel, callOptions);
    }

    @java.lang.Override
    protected ReplayControlBlockingStub build(
        io.grpc.Channel channel, io.grpc.CallOptions callOptions) {
      return new ReplayControlBlockingStub(channel, callOptions);
    }

    /**
     */
    public debug.platform.v1.StartReplayResponse startReplay(debug.platform.v1.StartReplayRequest request) {
      return io.grpc.stub.ClientCalls.blockingUnaryCall(
          getChannel(), getStartReplayMethod(), getCallOptions(), request);
    }

    /**
     */
    public debug.platform.v1.RestoreResponse restoreToEvent(debug.platform.v1.RestoreRequest request) {
      return io.grpc.stub.ClientCalls.blockingUnaryCall(
          getChannel(), getRestoreToEventMethod(), getCallOptions(), request);
    }

    /**
     */
    public debug.platform.v1.StepResponse step(debug.platform.v1.StepRequest request) {
      return io.grpc.stub.ClientCalls.blockingUnaryCall(
          getChannel(), getStepMethod(), getCallOptions(), request);
    }

    /**
     */
    public debug.platform.v1.ContinueResponse continue_(debug.platform.v1.ContinueRequest request) {
      return io.grpc.stub.ClientCalls.blockingUnaryCall(
          getChannel(), getContinueMethod(), getCallOptions(), request);
    }

    /**
     */
    public debug.platform.v1.ListEventsResponse listEvents(debug.platform.v1.ListEventsRequest request) {
      return io.grpc.stub.ClientCalls.blockingUnaryCall(
          getChannel(), getListEventsMethod(), getCallOptions(), request);
    }
  }

  /**
   * A stub to allow clients to do ListenableFuture-style rpc calls to service ReplayControl.
   */
  public static final class ReplayControlFutureStub
      extends io.grpc.stub.AbstractFutureStub<ReplayControlFutureStub> {
    private ReplayControlFutureStub(
        io.grpc.Channel channel, io.grpc.CallOptions callOptions) {
      super(channel, callOptions);
    }

    @java.lang.Override
    protected ReplayControlFutureStub build(
        io.grpc.Channel channel, io.grpc.CallOptions callOptions) {
      return new ReplayControlFutureStub(channel, callOptions);
    }

    /**
     */
    public com.google.common.util.concurrent.ListenableFuture<debug.platform.v1.StartReplayResponse> startReplay(
        debug.platform.v1.StartReplayRequest request) {
      return io.grpc.stub.ClientCalls.futureUnaryCall(
          getChannel().newCall(getStartReplayMethod(), getCallOptions()), request);
    }

    /**
     */
    public com.google.common.util.concurrent.ListenableFuture<debug.platform.v1.RestoreResponse> restoreToEvent(
        debug.platform.v1.RestoreRequest request) {
      return io.grpc.stub.ClientCalls.futureUnaryCall(
          getChannel().newCall(getRestoreToEventMethod(), getCallOptions()), request);
    }

    /**
     */
    public com.google.common.util.concurrent.ListenableFuture<debug.platform.v1.StepResponse> step(
        debug.platform.v1.StepRequest request) {
      return io.grpc.stub.ClientCalls.futureUnaryCall(
          getChannel().newCall(getStepMethod(), getCallOptions()), request);
    }

    /**
     */
    public com.google.common.util.concurrent.ListenableFuture<debug.platform.v1.ContinueResponse> continue_(
        debug.platform.v1.ContinueRequest request) {
      return io.grpc.stub.ClientCalls.futureUnaryCall(
          getChannel().newCall(getContinueMethod(), getCallOptions()), request);
    }

    /**
     */
    public com.google.common.util.concurrent.ListenableFuture<debug.platform.v1.ListEventsResponse> listEvents(
        debug.platform.v1.ListEventsRequest request) {
      return io.grpc.stub.ClientCalls.futureUnaryCall(
          getChannel().newCall(getListEventsMethod(), getCallOptions()), request);
    }
  }

  private static final int METHODID_START_REPLAY = 0;
  private static final int METHODID_RESTORE_TO_EVENT = 1;
  private static final int METHODID_STEP = 2;
  private static final int METHODID_CONTINUE = 3;
  private static final int METHODID_LIST_EVENTS = 4;

  private static final class MethodHandlers<Req, Resp> implements
      io.grpc.stub.ServerCalls.UnaryMethod<Req, Resp>,
      io.grpc.stub.ServerCalls.ServerStreamingMethod<Req, Resp>,
      io.grpc.stub.ServerCalls.ClientStreamingMethod<Req, Resp>,
      io.grpc.stub.ServerCalls.BidiStreamingMethod<Req, Resp> {
    private final AsyncService serviceImpl;
    private final int methodId;

    MethodHandlers(AsyncService serviceImpl, int methodId) {
      this.serviceImpl = serviceImpl;
      this.methodId = methodId;
    }

    @java.lang.Override
    @java.lang.SuppressWarnings("unchecked")
    public void invoke(Req request, io.grpc.stub.StreamObserver<Resp> responseObserver) {
      switch (methodId) {
        case METHODID_START_REPLAY:
          serviceImpl.startReplay((debug.platform.v1.StartReplayRequest) request,
              (io.grpc.stub.StreamObserver<debug.platform.v1.StartReplayResponse>) responseObserver);
          break;
        case METHODID_RESTORE_TO_EVENT:
          serviceImpl.restoreToEvent((debug.platform.v1.RestoreRequest) request,
              (io.grpc.stub.StreamObserver<debug.platform.v1.RestoreResponse>) responseObserver);
          break;
        case METHODID_STEP:
          serviceImpl.step((debug.platform.v1.StepRequest) request,
              (io.grpc.stub.StreamObserver<debug.platform.v1.StepResponse>) responseObserver);
          break;
        case METHODID_CONTINUE:
          serviceImpl.continue_((debug.platform.v1.ContinueRequest) request,
              (io.grpc.stub.StreamObserver<debug.platform.v1.ContinueResponse>) responseObserver);
          break;
        case METHODID_LIST_EVENTS:
          serviceImpl.listEvents((debug.platform.v1.ListEventsRequest) request,
              (io.grpc.stub.StreamObserver<debug.platform.v1.ListEventsResponse>) responseObserver);
          break;
        default:
          throw new AssertionError();
      }
    }

    @java.lang.Override
    @java.lang.SuppressWarnings("unchecked")
    public io.grpc.stub.StreamObserver<Req> invoke(
        io.grpc.stub.StreamObserver<Resp> responseObserver) {
      switch (methodId) {
        default:
          throw new AssertionError();
      }
    }
  }

  public static final io.grpc.ServerServiceDefinition bindService(AsyncService service) {
    return io.grpc.ServerServiceDefinition.builder(getServiceDescriptor())
        .addMethod(
          getStartReplayMethod(),
          io.grpc.stub.ServerCalls.asyncUnaryCall(
            new MethodHandlers<
              debug.platform.v1.StartReplayRequest,
              debug.platform.v1.StartReplayResponse>(
                service, METHODID_START_REPLAY)))
        .addMethod(
          getRestoreToEventMethod(),
          io.grpc.stub.ServerCalls.asyncUnaryCall(
            new MethodHandlers<
              debug.platform.v1.RestoreRequest,
              debug.platform.v1.RestoreResponse>(
                service, METHODID_RESTORE_TO_EVENT)))
        .addMethod(
          getStepMethod(),
          io.grpc.stub.ServerCalls.asyncUnaryCall(
            new MethodHandlers<
              debug.platform.v1.StepRequest,
              debug.platform.v1.StepResponse>(
                service, METHODID_STEP)))
        .addMethod(
          getContinueMethod(),
          io.grpc.stub.ServerCalls.asyncUnaryCall(
            new MethodHandlers<
              debug.platform.v1.ContinueRequest,
              debug.platform.v1.ContinueResponse>(
                service, METHODID_CONTINUE)))
        .addMethod(
          getListEventsMethod(),
          io.grpc.stub.ServerCalls.asyncUnaryCall(
            new MethodHandlers<
              debug.platform.v1.ListEventsRequest,
              debug.platform.v1.ListEventsResponse>(
                service, METHODID_LIST_EVENTS)))
        .build();
  }

  private static abstract class ReplayControlBaseDescriptorSupplier
      implements io.grpc.protobuf.ProtoFileDescriptorSupplier, io.grpc.protobuf.ProtoServiceDescriptorSupplier {
    ReplayControlBaseDescriptorSupplier() {}

    @java.lang.Override
    public com.google.protobuf.Descriptors.FileDescriptor getFileDescriptor() {
      return debug.platform.v1.DebugPlatformV1.getDescriptor();
    }

    @java.lang.Override
    public com.google.protobuf.Descriptors.ServiceDescriptor getServiceDescriptor() {
      return getFileDescriptor().findServiceByName("ReplayControl");
    }
  }

  private static final class ReplayControlFileDescriptorSupplier
      extends ReplayControlBaseDescriptorSupplier {
    ReplayControlFileDescriptorSupplier() {}
  }

  private static final class ReplayControlMethodDescriptorSupplier
      extends ReplayControlBaseDescriptorSupplier
      implements io.grpc.protobuf.ProtoMethodDescriptorSupplier {
    private final java.lang.String methodName;

    ReplayControlMethodDescriptorSupplier(java.lang.String methodName) {
      this.methodName = methodName;
    }

    @java.lang.Override
    public com.google.protobuf.Descriptors.MethodDescriptor getMethodDescriptor() {
      return getServiceDescriptor().findMethodByName(methodName);
    }
  }

  private static volatile io.grpc.ServiceDescriptor serviceDescriptor;

  public static io.grpc.ServiceDescriptor getServiceDescriptor() {
    io.grpc.ServiceDescriptor result = serviceDescriptor;
    if (result == null) {
      synchronized (ReplayControlGrpc.class) {
        result = serviceDescriptor;
        if (result == null) {
          serviceDescriptor = result = io.grpc.ServiceDescriptor.newBuilder(SERVICE_NAME)
              .setSchemaDescriptor(new ReplayControlFileDescriptorSupplier())
              .addMethod(getStartReplayMethod())
              .addMethod(getRestoreToEventMethod())
              .addMethod(getStepMethod())
              .addMethod(getContinueMethod())
              .addMethod(getListEventsMethod())
              .build();
        }
      }
    }
    return result;
  }
}
