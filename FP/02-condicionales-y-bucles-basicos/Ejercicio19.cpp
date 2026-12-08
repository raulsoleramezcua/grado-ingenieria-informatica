#include<iostream>
using namespace std;
int main()
{
    int a,b,aux,resto;
    do{
    cout<<"Introduce numero: ";
    cin>>a;
    cout<<"Introduce numero: ";
    cin>>b;
    }while(a<0||b<0);
    if(a<b){
        aux=a;
        a=b;
        b=aux;
    }
    while(a%b!=0){
        resto=a%b;
        a=b;
        b=resto;
    }
    cout<<b;
    return 0;
}
