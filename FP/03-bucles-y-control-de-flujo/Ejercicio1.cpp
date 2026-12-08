#include<iostream>
using namespace std;
int main()
{
    int n;
    do{
       cout<<"Introduce un numero(0-10): ";
       cin>>n;
    }while(n<1||n>10);
    for(int i=0;i<=10;i++){
        cout<<n<<"*"<<i<<"= "<<n*i<<endl;
    }
    return 0;
}
