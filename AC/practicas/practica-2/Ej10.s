.data
array:.word 1,2,3,4,5,6,7,8,9,10,11,12,13,14,15,16
.text
li a7,1
li a1,4
li a2,4
la t0,array
bucle1:
    lw a3,0(t0)
        add,a0,a0,a3
        addi a2,a2,-1
        addi t0,t0,16
        blt zero,a2,bucle1
        ecall
        li a0,0
        j bucle2
    bucle2:
         addi a1,a1,-1
         addi t0,t0,-60
        li a2,4
        blt zero a1,bucle1
        j fin
fin:
    li a7,10
    ecall