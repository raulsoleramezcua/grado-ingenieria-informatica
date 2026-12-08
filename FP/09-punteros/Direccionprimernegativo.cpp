#include<iostream>
using namespace std;
int *primer_negativo(int v[],int t){
    for(int i=0;i<t;i++){
        if(v[i]<0){
            return &v[i];
        }
    }
    return 0;
}
int main()
{
    int v[]={3,6,7,8,-9};
    int t=5;
    int *p = primer_negativo(v,t);
    if(p!=0){
        cout<<"La direccion del primer negativo es "<<p<<endl;
        cout<<"El primer negativo es "<<*p<<endl;
        cout<<"El primer negativo ocupa la posicion "<<p-&v[0]<<" en el vector"<<endl;
    }
    else cout<<"No hay ningun negativo en el vector"<<endl;
    return 0;
}
