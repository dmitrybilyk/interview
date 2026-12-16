Work that mostly waits, not computes - the thread is idle while something else finishes (HTTP
calls, DB queries, file I/O, messaging). Since threads are idle rather than calculating, you can
afford way more of them than CPU cores.

Best fit in Java 21+: one virtual thread per task, see `virtual_threads.md`.
Run `PlatformVsVirtualDemo` to see the difference.
