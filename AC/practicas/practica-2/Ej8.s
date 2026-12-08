.data
v: .word 7,4,23,12,6,20,17,8,3,10
.text
li a7,1
la t0,v
li a0,0
li a1,0
li a2,9
lw a3,0,t0
lw a4,0,t0
addi t0,t0,4
bucle:
    lw a1,0,t0
    addi t0,t0,4
    addi a2,a2,-1
    menor:
        bge a1,a3,mayor
        mv a3,a1
    mayor:
        blt a1,a4,control
        mv a4,a1
    control:
        blt zero,a2,bucle
        
        ecall