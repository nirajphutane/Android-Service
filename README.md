# 🎯 Android-Service

---

## 🟢 Service in Android:
- A Service in Android is a component that runs operations in the background without a direct user interface.
- It is useful for tasks that need to continue running even when the app is not in the foreground, or even when the user has switched to another app.
- It runs on the main thread by default.
- Services can run independently of UI components like Activities and Fragments.
- Only one instance of that service class can exist in a process at a time.
- If you call startForegroundService() (or startService()) multiple times while it’s already running, Android does not spin up multiple instances. Instead, it just routes those new start requests into the same running instance by calling onStartCommand() again with the new Intent.
- The only way to get more than one instance would be across different processes (e.g., if you declare your service with android:process=":remote" in the manifest). Each process can have its own copy.
- So in case:
    - App opens → you call startForegroundService() → service starts, goes foreground.
    - App opens again (without stopping service) → you call startForegroundService() again → same instance gets another onStartCommand() call.

---

## 🟢 Types of Services: 
  According to the nature of execution, services are divided into two main types: Foreground Service and Background Service. Furthermore, based on lifecycle management, both Foreground and Background services can be classified as Started Service and Bound Service.

  As per the nature of execution, services are divided into two main types:

### 1. Started Service:
- It starts via startService() or startForegroundService() call.
- It runs in the background independently of the calling UI (Activity / Fragment).
- Only one-way communication can be done from UI -> Service via Intent. ( UI → Service)
- Must be stopped explicitly by stopSelf() calling inside the service or stopService() calling outside the service.
- Started = Fire-and-forget, survives without UI.
- Lifecycle:
  1. onCreate() → called once when the service is first created.
  2. onStartCommand() → called every time startService() or startForegroundService() is invoked.
  3. Running → Service continues until explicitly stopped (stopSelf() or stopService()).
  4. onDestroy() → called once when the service is finally destroyed.

```
   App calls startService() or startForegroundService()
            │
            ▼
   ┌─────────────────────┐
   │   onCreate()        │   ← only once (when the service is first created)
   └─────────────────────┘
            │
            ▼
   ┌─────────────────────┐
   │ onStartCommand()    │   ← called every time startService() is called
   └─────────────────────┘
            │
            ▼
   Service keeps running
 (independent of Activity)
            │
   ┌─────────────────────┐
   │ stopSelf() /        │   ← service decides to stop itself
   │ stopService()       │   ← or app tells system to stop
   └─────────────────────┘
            │
            ▼
   ┌─────────────────────┐
   │   onDestroy()       │   ← cleanup before service dies
   └─────────────────────┘
```


### 2. Bound Service:
- It started via bindService().
- It is tied to the lifecycle of the client (Activity/Fragment).
- It allows two-way communication (Activity/Fragment ↔ Service) via a binder object (UI ↔ Service). (direct calls, return values, flows possible)
- Multiple clients (activities/fragments) can bind to the same service.
- Destroyed automatically when all clients unbind.
- Bound = Communication bridge, tied to UI lifecycle (dies when all clients unbind).
- Lifecycle:
  1. onCreate() → called once when the service is created.
	2. onBind() → called when a client binds using bindService(). Returns IBinder.
	3. Clients interact → Activities/Fragments call service methods directly.
	4. onUnbind() → called when all clients unbind.
	5. onDestroy() → cleanup happens. (If no one is bound and the service is not started → service is destroyed.)

```
     App calls bindService()
            │
            ▼
   ┌─────────────────────┐
   │   onCreate()        │   ← called once when first client binds
   └─────────────────────┘
            │
            ▼
   ┌─────────────────────┐
   │   onBind()          │   ← returns IBinder to client
   └─────────────────────┘
            │
            ▼
   Clients directly call service methods
   (via IBinder)
            │
   ┌─────────────────────┐
   │ onUnbind()          │   ← when a client disconnects
   └─────────────────────┘
            │
   If no clients remain bound
   AND service not started:
            │
            ▼
   ┌─────────────────────┐
   │   onDestroy()       │   ← service cleaned up & destroyed
   └─────────────────────┘
```


Further, as per lifecycle management, both Foreground and Background services can be classified as:

### 1. Foreground Service:
- A Foreground Service is a service that the user is actively aware of. It performs a task that must keep running even if the app is in the background or closed.
- It always runs with a visible, ongoing notification in the status bar. This is mandatory so the user knows the service is active.
- It continues to run even if the user closes the app or removes it from the recent apps list (until you stop it).
- It must start with:
  - startForegroundService() (for API 26+), or startService() (below API 26).
  - And inside onStartCommand(), you must call startForeground(notificationId, notification).

### 2. Background Service:
- A Background Service runs without direct user awareness (no persistent notification). It executes tasks silently in the background.
- No notification is shown to the user. This is why Android restricts background services heavily (to prevent hidden battery drain).
- Not reliably anymore. Since Android 8.0 (Oreo), background services have strict limitations: 
  - They cannot run freely when the app is closed.
  - The system kills them after a short time.
- They are started with startService(). (But on Android O+, must use WorkManager for Modern Android)

---

## 🟢 Binding + Foreground/Background:
- You can also mix both (start + bind), useful for long tasks that also need interaction.
- Once you call startForegroundService() + startForeground() → the service becomes a Started Foreground Service.
- You must call startForegroundService() for long-lived foreground services (Android O+).
- You can bind after starting → get a live communication channel.
- When UI goes away, the service keeps running because it was started.
- When UI comes back, it can rebind and resume talking to the same service instance.
- If you don’t stopService() or stopSelf(), the service keeps running forever.
- Started + Bound Together (Foreground + Binding)
  - Service is started → so it will continue running, independent of UI.
	- UI may also bind → so it can call service methods.
	- When Activity/Fragment is destroyed: Binding ends → service is still alive because it was started.
	- When Activity/Fragment restarts: Rebind → to the same service instance.

---
 
## 🟢 Quick Rule of Thumb:
- Started only → independent of UI.
- Bound only → tied to UI lifecycle.
- Started + Bound → independent (keeps running) + communicative when UI is present.

---

## 🟢 Flages:

When your service is killed by the system (e.g., low memory), Android looks at the return flag from onStartCommand() to decide what to do next:

### 1 .START_STICKY
- System recreates the service after it has enough resources.
- onStartCommand() is called again, but the Intent may be null.
- Use this for long-running background tasks

### 2. START_NOT_STICKY
- System does not recreate the service after it’s killed.
- You’d need to restart it explicitly.
- Good for tasks that aren’t critical.

### 3. START_REDELIVER_INTENT
- System recreates the service and redelivers the last Intent you gave it.
- Guarantees that your last task will resume properly.

---


