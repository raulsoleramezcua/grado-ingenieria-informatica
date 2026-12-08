#include <stdio.h>
#include "ivector/ivector.h"
int factibilidad(int sumapar,int sumaimpar,int nrestante){
    if(nrestante==1){
        if(sumapar==sumaimpar){
            return -1;
        }else{
            if(sumapar>sumaimpar){
                if((sumaimpar+5)<sumapar){
                    return -1;
                }else{
                    return 1;
                }
            }else{
                if(sumaimpar>sumapar&&(sumapar+5)<sumaimpar){
                    return -1;
                }else{
                    return 1;
                }
            }
        }
    }else{
        if(nrestante>1){
            if(sumapar>sumaimpar&&(nrestante*5)<sumapar){
                return -1;
            }
            if(sumaimpar>sumapar&&(nrestante*5)<sumapar){
                return -1;
            }else{
                return 1;
            }
        }
    }
}
void telematica1(ivector v,int tam,ivector sol,int n,int paso,int *sumapar,int *sumaimpar,int *k){
    if(paso==n&&*sumapar==*sumaimpar){
        for(int i=0;i<n;i++){
            printf("%*d",4,sol[i]);
        }
    }else{
        int valor= factibilidad(*sumapar,*sumaimpar,n-paso);
        if(valor==1){
            sol[*k]=v[paso];
            if(v[paso]%2==0){
                sumapar+=v[paso];
            }else{
                sumaimpar+=v[paso];
            }
            telematica1(v,tam,sol,n,paso+1,sumapar,sumaimpar,k);
        }
        if(v[paso]%2==0){
            sumapar-=v[paso];
        }else{
            sumaimpar-=v[paso];
        }
        k-=1;
    }
}
int main() {

    return 0;
}
