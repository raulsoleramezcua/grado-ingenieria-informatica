#include<iostream>
using namespace std;
const int TMAX=3;
void cambio_de_signo(int v[TMAX]){
    int i=0;
    for(int i=0;i<TMAX;i++){
            v[i]=v[i]*-1;
    }
}


int main(void)
{
    int v[TMAX];
    for(int i=0;i<TMAX;i++){
        cout<<"Introduce un elemento: ";
        cin>>v[i];
    }
    cambio_de_signo(v);
    for(int i=0;i<TMAX;i++){
        cout<<v[i]<<endl;
    }
    return 0;
}

