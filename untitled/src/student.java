class student extends person{
    String grade;

    public student(String name,int age, String grade){
        super(name,age);
        this.grade= grade;

    }
    public void DisplayDetails(){//method
        System.out.println("Student Name: "+name);
        System.out.println("Student age: "+age);
        System.out.println("Student grade: "+grade);
    }
}