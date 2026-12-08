#include<iostream>
using namespace std;
void maximo_minimo(int v[],int t, int *mayor, int *menor){
    *mayor=v[0];
    *menor = v[0];

    for(int i=0;i<t;i++){
        if(v[i]>*mayor){
            *mayor=v[i];
        }
        if(v[i]<*menor){
            *menor=v[i];
        }
    }
}


int main()
{
    const int t=4;
    int v[]={8,3,15,1};
    int maximo, minimo;
    maximo_minimo(v,t,&maximo, &minimo);
    cout<<"El maximo del vector es "<<maximo<<endl;
    cout<<"El minimo del vector es "<<minimo<<endl;
    return 0;
}
