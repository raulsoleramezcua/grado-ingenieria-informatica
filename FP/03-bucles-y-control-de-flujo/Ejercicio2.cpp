#include<iostream>
using namespace std;
int main()
{
    int n,mayores;
    n=-1;
    while(n!=0){
        cout<<"Introduce un numero(0 para terminar): ";
        cin>>n;
        if(n>0){
            mayores++;
        }
    }
    cout<<"Has introducido "<<mayores<<" numeros mayores que 0";
    return 0;
}
