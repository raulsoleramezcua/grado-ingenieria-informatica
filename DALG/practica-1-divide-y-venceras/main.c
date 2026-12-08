#include <stdio.h>
#include "ivector.h"

#define TAM 5
#define umbral 2
void ordenaClasico(ivector v,int ini,int fin){
    for(int i=ini;i<=fin;i++){
        for(int j=ini;j<=fin;j++){
            if(v[j]>v[j+1]){
                int aux=v[j+1];
                v[j+1]=v[j];
                v[j]=aux;
            }
        }
    }
}
void ordenaDYV(ivector v,int ini,int fin){
    int tam=(fin-ini)+1;
    if(tam<umbral){
        ordenaClasico(v,ini,fin);
    }else{
        int mitad=(ini+fin)/2;
        ordenaDYV(v,ini,mitad);
        ordenaDYV(v,mitad+1,fin);
        int i=ini;
        int j=mitad+1;
        int n=0;
        ivector aux= icreavector((fin-ini)+1);
        while(i!=mitad+1&&j!=fin+1){
            if(v[i]<v[j]){
                aux[n]=v[i];
                n++;
                i++;
            }else{
                aux[n]=v[j];
                n++;
                j++;
            }
        }
        if(i!=mitad){
            for(int k=ini;k<=mitad;k++){
                aux[n]=v[k];
                n++;
            }
        }else{
            for(int k=mitad+1;k<=fin;k++){
                aux[n]=v[k];
                n++;
            }
        }
        for(int k=ini;k<=fin;k++){
            v[k]=aux[k];
        }
        ifreevector(&aux);
    }
}
int buscaClasico(ivector v,int ini,int fin,int ele){
    for(int i=ini;i<=fin;i++){
        if(v[i]==ele){
            return i;
        }
    }
    return -1;
}
int buscaDYV(ivector v,int ini,int fin,int ele){
    int tam=fin-ini+1;
    if(tam<=umbral){
        return buscaClasico(v,ini,fin,ele);
    }else{
        int tercio=(fin-ini)/3;
        if(ele<tercio){
            return buscaDYV(v,ini,tercio,ele);
        }else{
            if(ele<tercio+ini){
                return buscaDYV(v,tercio,tercio+ini,ele);
            }
        }
    }
}
int main() {

    ivector v;
    v=icreavector(TAM);
    v[0]=8;
    v[1]=3;
    v[2]=9;
    v[3]=1;
    v[4]=7;
    ordenaDYV(v,0,4);
    for(int i=0;i<TAM;i++){
        printf("%*d",4,v[i]);
    }

}
