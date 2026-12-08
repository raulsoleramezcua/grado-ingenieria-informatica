#include <stdio.h>
#include "fvector/fvector.h"
#include "ivector/ivector.h"
#include "imatriz2d/imatriz2d.h"
#include <math.h>
float ejercicio1(int n){
    fvector v= fcreavector(n+1);
    v[0]=0;
    for(int i=1;i<=n;i++){
        float suma=0;
        for(int j=1;j<i;j++){
            suma+=v[j];
        }
        v[i]=(float)(i+((suma*2.0)/i));
        printf("%*f",4,v[i]);
        printf("\n");
    }
    float res=v[n];
    ffreevector(&v);
    return res;
}
void ejercicio2(int f,int c){
    imatriz2d mat= icreamatriz2d(f+1,c+1);
    for(int i=0;i<=c;i++){
        mat[i][0]=0;
    }
    for(int i=0;i<=c;i++){
        mat[i][1]=i;
    }
    for(int n=0;n<=f;n++){
        for(int m=2;m<=c;m++){
            mat[n][m]=mat[n][(int)floor(m/2.0)]+mat[n][(int) ceil(m/2.0)];
        }
    }
    ifreematriz2d(&mat);
}
int main() {
    /*
    float res= ejercicio1(3);
    printf("%*f",4,res);
     */
    ejercicio1(5);
    return 0;
}
