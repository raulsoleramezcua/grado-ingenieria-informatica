#include<iostream>
using namespace std;
int main()
{
    float limite,suma=0,peso;
    do{
        cout<<"Introduce el limite de kilos diarios: ";
        cin>>limite;
    }while(limite<=0);
    peso=1;
    while(suma<=limite&&peso!=0){
        do{
        cout<<"Introduce peso de la presa(pulse 0 para terminar): ";
        cin>>peso;
        }while(peso<0);
        suma=suma+peso;
        cout<<"La suma total es: "<<suma<<endl;
    }
        if(suma>limite){
            cout<<"te has pasado del limite de diario";
            peso==1;
        }else{
            cout<<"has elegido dejar de sumar peso";
        }
    return 0;
}
