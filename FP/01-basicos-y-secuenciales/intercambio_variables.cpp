#include<iostream>
using namespace std;
int main()
{
    int a,b,c,d;
    cout<<"a: ";
    cin>>a;
    cout<<"b: ";
    cin>>b;
    cout<<"c: ";
    cin>>c;
    d=b;
    b=a;
    d=c;
    a=d;
    cout<<"a: "<<a<<"b: "<<b<<"c: "<<c;
    return 0;
}
