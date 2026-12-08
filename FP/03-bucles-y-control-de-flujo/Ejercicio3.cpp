#include<iostream>
using namespace std;
int main()
{
    int suma=0;
    for(int i=1;i<=10;i++){
        suma= suma+(i*i);
    }
    cout<<"El resultado de la suma de los cuadrados de los numeros enteros del 1 al 10 es = "<<suma;
    return 0;
}
