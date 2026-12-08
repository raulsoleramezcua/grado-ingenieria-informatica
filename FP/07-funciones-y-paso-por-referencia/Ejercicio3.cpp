#include<iostream>
using namespace std;
const int TMAX=3;
void suma_elementos(int v[TMAX],int &suma){
    int i=0;
    suma=0;
    for(int i=0;i<TMAX;i++){
            suma=suma+v[i];
    }
}


int main(void)
{
    int v[TMAX],suma;
    for(int i=0;i<TMAX;i++){
        cout<<"Introduce un elemento: ";
        cin>>v[i];
    }
    suma_elementos(v,suma);
    cout<<"La suma de los elementos es: "<<suma<<endl;
    return 0;
}
