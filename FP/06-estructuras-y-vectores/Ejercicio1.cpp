#include<iostream>
using namespace std;
int main()
{
    struct Tetapa{
    int horas,minutos,segundos;
    };
   // Tetapa etapas[]={(1,6,9),(2,45,59)(1,20,24)};definir vector
    //int t=3;
    Tetapa total={0,0,0};
    //total.horas=0;total.minutos=0;total.segundos=0*/
    const int TMAX=100;
    Tetapa etapas[TMAX];
    int t;
    cout<<"Introduce numero de etapas: ";
    cin>>t;
    for(int i=0;i<t;i++){
        cout<<"Datos etapa "<<i+1<<": "<<endl;
        cout<<"      horas: ";
        cin>>etapas[i].horas;
        cout<<"      minutos: ";
        cin>>etapas[i].minutos;
        cout<<"      segundos: ";
        cin>>etapas[i].segundos;
    }
    for(int i=0;i<t;i++){
        total.segundos+=etapas[i].segundos;
    }
    cout<<total.segundos<<endl;
    total.minutos += total.segundos/60;
    total.segundos +=total.segundos%60;
    for(int i=0;i<t;i++){
        total.minutos+=etapas[i].minutos;
    }
     total.horas = total.minutos/60;
    total.minutos =total.minutos%60;
    for(int i=0;i<t;i++){
        total.horas+=etapas[i].horas;
    }
    cout<<"Tiempo total empleado: "<< total.horas<<":"<<total.minutos<<":"<<total.segundos<<":"<<endl;
    return 0;
}
