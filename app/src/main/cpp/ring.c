#include <jni.h>
#include <linux/input.h>
#include <fcntl.h>
#include <unistd.h>
#include <errno.h>
#include <poll.h>
#include <string.h>
#include <sys/ioctl.h>
#include <time.h>
#include <stdio.h>
#define JNI(x) JNIEXPORT jint JNICALL Java_de_radblatt_ring_Bridge_##x
JNI(openRing)(JNIEnv *e,jclass c,jint n,jstring id) {
 char path[64],name[96]={0},uniq[128]={0};
 snprintf(path,sizeof(path),"/dev/input/event%d",n);
 int fd=open(path,O_RDONLY|O_CLOEXEC|O_NONBLOCK);
 if(fd<0) return -errno;
 struct input_id info={0};
 if(ioctl(fd,EVIOCGNAME(sizeof(name)-1),name)<0 || strcmp(name,"JX-11") ||
    ioctl(fd,EVIOCGID,&info)<0 || info.bustype!=BUS_BLUETOOTH) { close(fd); return -ENODEV; }
 ioctl(fd,EVIOCGUNIQ(sizeof(uniq)-1),uniq);
 const char *selected=(*e)->GetStringUTFChars(e,id,0);
 int mismatch=selected && *selected && strcasecmp(uniq,selected);
 if(selected) (*e)->ReleaseStringUTFChars(e,id,selected);
 if(mismatch){close(fd);return -ENODEV;}
 int clk=CLOCK_MONOTONIC;
 if(ioctl(fd,EVIOCSCLOCKID,&clk)<0 || ioctl(fd,EVIOCGRAB,1)<0){ int err=errno;close(fd);return -err; }
 return fd;
}
JNI(touchDown)(JNIEnv *e,jclass c,jint fd){
 unsigned char keys[(KEY_MAX+8)/8]={0};
 if(ioctl(fd,EVIOCGKEY(sizeof(keys)),keys)<0)return 0;
 return (keys[BTN_TOUCH/8]>>(BTN_TOUCH%8))&1;
}
JNI(axis)(JNIEnv *e,jclass c,jint fd){
 struct input_absinfo a;
 return ioctl(fd,EVIOCGABS(ABS_Y),&a)<0?-1:a.value;
}
JNI(next)(JNIEnv *e,jclass c,jint fd,jint wait,jlongArray dest){
 struct pollfd p={fd,POLLIN,0};
 int ok=poll(&p,1,wait);
 if(!ok || (ok<0 && errno==EINTR))return 0;
 struct input_event ev;
 if(ok<0 || read(fd,&ev,sizeof(ev))!=sizeof(ev))return -1;
 jlong values[4]={ev.type,ev.code,ev.value,((jlong)ev.time.tv_sec)*1000+ev.time.tv_usec/1000};
 (*e)->SetLongArrayRegion(e,dest,0,4,values);
 return 1;
}
JNI(release)(JNIEnv *e,jclass c,jint fd){return close(fd);}
