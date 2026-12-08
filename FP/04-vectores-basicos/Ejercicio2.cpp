#include<iostream>
using namespace std;
int main()
{
    int numeros[5];
    int i;
    for(int i=5;i<=0;i--)
    {
        cout<<"Introduzca un numero ";
        cin>>numeros[i];
    }
    for(int i=5;i<=0;i--){
        cout<<i<<" -> "<<numeros[i]<<endl;
    }
    return 0;
}

