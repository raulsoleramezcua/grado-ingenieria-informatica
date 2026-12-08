#include <stdio.h>
#include "imatriz2d.h"
#include "ivector.h"
//ejercicio2
void ejercicio2(ivector v,int t1,ivector w,int t2){
    for(int i=0;i<t1;i++){
        int menor=v[i];
        int pos;
        for(int j=i;j<t2;j++){
            if(w[j]>=v[i]&&w[j]<menor){
                menor=w[j];
                pos=j;
            }
        }
        w[pos]=w[i];
        w[i]=menor;
    }
}
int main() {

    return 0;
}
