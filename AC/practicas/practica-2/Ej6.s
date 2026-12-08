.data
array: .word 7,4,23,12,6,20,17,8,3,10
.text

li a7,1
li a0,0
li a1,5
la t0,array
bucle:
    lw a2,0(t0)
    add a0,a0,a2
    addi a1,a1,-1
    addi t0,t0,8
    blt zero,a1,bucle
    j fin

fin:
    ecall