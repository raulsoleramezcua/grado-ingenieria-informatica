#include<iostream>
using namespace std;
int main()
{
    char opcion;
    int n;
    float nota,suma,media;
    opcion='s';
    while(opcion=='s'||opcion=='S'){
        do{
            cout<<"¿Cuantas asignaturas tienes? ";
            cin>>n;
        }while(n<=0);
        suma=0;
        for(int i=1;i<=n;i++){
            do{
                cout<<"Introduce nota(0-10): ";
                cin>>nota;
            }while(nota<0||nota>10);
            suma=suma+nota;
        }
        media=suma/n;
        cout<<"Nota media: "<<media<<endl;
        cout<<"Pulsa s para seguir si no, pulse otra tecla para finalizar:"<<endl;
        cin>>opcion;
    }
    return 0;
}
